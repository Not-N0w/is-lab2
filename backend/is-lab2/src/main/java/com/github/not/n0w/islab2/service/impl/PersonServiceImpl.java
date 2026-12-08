package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.exception.ConflictException;
import com.github.not.n0w.islab2.exception.NotFoundException;
import com.github.not.n0w.islab2.model.core.LabWork;
import com.github.not.n0w.islab2.model.core.Location;
import com.github.not.n0w.islab2.model.core.Person;
import com.github.not.n0w.islab2.model.core.Country;
import com.github.not.n0w.islab2.model.dto.PersonRequestDto;
import com.github.not.n0w.islab2.repository.LabWorkRepository;
import com.github.not.n0w.islab2.repository.PersonRepository;
import com.github.not.n0w.islab2.service.LocationService;
import com.github.not.n0w.islab2.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {
    private final PersonRepository personRepository;
    private final LabWorkRepository labWorkRepository;
    private final LocationService locationService;

    private record PersonProfile(String name, Country nationality, Float x, Float y, Double z) {}

    private String normalizeName(String name) {
        return name == null ? null : name.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private Float normalizeCoordinate(Float value) {
        return value != null && value == 0f ? 0f : value;
    }

    private Double normalizeCoordinate(Double value) {
        return value != null && value == 0d ? 0d : value;
    }

    private PersonProfile profileOf(Person person) {
        Location location = person.getLocation();
        return new PersonProfile(
                normalizeName(person.getName()),
                person.getNationality(),
                location == null ? null : normalizeCoordinate(location.getX()),
                location == null ? null : normalizeCoordinate(location.getY()),
                location == null ? null : normalizeCoordinate(location.getZ())
        );
    }

    private void checkUniqueProfiles(List<Person> candidates, Integer excludedId) {
        Set<PersonProfile> profiles = new HashSet<>();
        personRepository.findAll().stream()
                .filter(existing -> !Objects.equals(existing.getId(), excludedId))
                .map(this::profileOf)
                .forEach(profiles::add);

        for (Person candidate : candidates) {
            if (!profiles.add(profileOf(candidate))) {
                throw new ConflictException("Person profile must be unique");
            }
        }
    }

    @Override
    public void validateNewPersons(List<Person> persons) {
        if (persons == null || persons.isEmpty()) return;

        checkUniqueProfiles(persons, null);
        locationService.validateNewLocations(persons.stream()
                .map(Person::getLocation)
                .filter(Objects::nonNull)
                .filter(location -> location.getId() == null)
                .toList());
    }

    private Person mapPerson(PersonRequestDto dto) {
        return Person.builder()
                .name(dto.getName())
                .eyeColor(dto.getEyeColor())
                .hairColor(dto.getHairColor())
                .nationality(dto.getNationality())
                .height(dto.getHeight())
                .location(resolveLocation(dto))
                .build();
    }

    private Location resolveLocation(PersonRequestDto dto) {
        Location location = dto.getLocation();
        if (location == null) {
            return locationService.getLocationById(dto.getLocationId());
        }
        if (location.getId() != null) {
            return locationService.getLocationById(location.getId());
        }
        return location;
    }

    @Retryable(
            retryFor = { CannotAcquireLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 50, random = true))
    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Integer createPerson(PersonRequestDto personDto) {
        Person person = mapPerson(personDto);
        validateNewPersons(List.of(person));
        return personRepository.save(person).getId();
    }

    @Override
    public List<Person> getAllPersons() {
        return new ArrayList<>((List<Person>) personRepository.findAll());
    }

    @Override
    public Person getPersonById(Integer id) {
        return personRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Person with id=" + id + " not found")
        );
    }

    @Override
    public List<Person> getPersonsByLocationId(Integer id) {
        return personRepository.getPersonsByLocationId(id);
    }

    private boolean isLocationRetained(Integer personId, Integer locationId) {
        List<Person> persons = getPersonsByLocationId(locationId);
        return persons.size() == 1 && Objects.equals(persons.get(0).getId(), personId);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void deletePerson(Integer id, boolean isDeleteStrategy) {
        Person person = getPersonById(id);
        if (!labWorkRepository.findAllByAuthor_Id(id).isEmpty()) {
            throw new ConflictException("Person with id=" + id + " is an author of lab works. Reassign them first");
        }

        Integer locationId = person.getLocation().getId();
        boolean isLocationRetained = isLocationRetained(id, locationId);

        personRepository.delete(person);
        if (isDeleteStrategy && isLocationRetained) {
            locationService.deleteLocation(locationId);
        }
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void updatePerson(PersonRequestDto person, Integer id, boolean isDeleteStrategy) {
        Person personEntity = getPersonById(id);
        Location oldLocation = personEntity.getLocation();
        Location location = resolveLocation(person);
        Person candidate = Person.builder()
                .name(person.getName())
                .eyeColor(person.getEyeColor())
                .hairColor(person.getHairColor())
                .nationality(person.getNationality())
                .height(person.getHeight())
                .location(location)
                .build();
        checkUniqueProfiles(List.of(candidate), id);
        if (location.getId() == null) {
            locationService.validateNewLocations(List.of(location));
        }

        personEntity.setLocation(location);
        personEntity.setName(person.getName());
        personEntity.setEyeColor(person.getEyeColor());
        personEntity.setHairColor(person.getHairColor());
        personEntity.setNationality(person.getNationality());
        personEntity.setHeight(person.getHeight());
        personRepository.saveAndFlush(personEntity);

        boolean isAnotherLocation = !Objects.equals(oldLocation.getId(), location.getId());
        if (isDeleteStrategy && isAnotherLocation && getPersonsByLocationId(oldLocation.getId()).isEmpty()) {
            locationService.deleteLocation(oldLocation.getId());
        }
    }

    @Override
    public List<LabWork> getRelatedLabWorks(Integer id) {
        return labWorkRepository.findAllByAuthor_Id(id);
    }

    @Override
    @Transactional
    public void loadPersons(List<@Valid PersonRequestDto> persons) {
        if (persons == null || persons.isEmpty()) return;

        List<Person> entities = persons.stream().map(this::mapPerson).toList();
        validateNewPersons(entities);
        personRepository.saveAll(entities);
    }
}
