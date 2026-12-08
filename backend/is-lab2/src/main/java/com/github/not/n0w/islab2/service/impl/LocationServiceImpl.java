package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.exception.ConflictException;
import com.github.not.n0w.islab2.exception.NotFoundException;
import com.github.not.n0w.islab2.model.core.Location;
import com.github.not.n0w.islab2.model.core.Person;
import com.github.not.n0w.islab2.model.dto.LocationRequestDto;
import com.github.not.n0w.islab2.repository.LocationRepository;
import com.github.not.n0w.islab2.repository.PersonRepository;
import com.github.not.n0w.islab2.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private final LocationRepository locationRepository;
    private final PersonRepository personRepository;

    private record CoordinatesKey(String x, String y, String z) {}

    private String rounded(Number value) {
        BigDecimal rounded = new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP);
        return rounded.signum() == 0 ? "0.00" : rounded.toPlainString();
    }

    private CoordinatesKey coordinatesKey(Location location) {
        return new CoordinatesKey(
                rounded(location.getX()),
                rounded(location.getY()),
                rounded(location.getZ())
        );
    }

    private void checkUniqueCoordinates(List<Location> candidates, Integer excludedId) {
        Set<CoordinatesKey> coordinates = new HashSet<>();
        locationRepository.findAll().stream()
                .filter(existing -> !Objects.equals(existing.getId(), excludedId))
                .map(this::coordinatesKey)
                .forEach(coordinates::add);

        for (Location candidate : candidates) {
            if (!coordinates.add(coordinatesKey(candidate))) {
                throw new ConflictException("Location coordinates must be unique");
            }
        }
    }

    @Override
    public void validateNewLocations(List<Location> locations) {
        if (locations != null && !locations.isEmpty()) {
            checkUniqueCoordinates(locations, null);
        }
    }

    @Override
    public Location getLocationById(Integer id) {
        return locationRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Location with id=" + id + " not found")
        );
    }


    @Retryable(
            retryFor = { CannotAcquireLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 50, random = true))
    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Integer createLocation(LocationRequestDto locationDto) {
        Location location = Location.builder()
                .x(locationDto.getX())
                .y(locationDto.getY())
                .z(locationDto.getZ())
                .name(locationDto.getName())
                .build();

        validateNewLocations(List.of(location));
        return locationRepository.save(location).getId();
    }

    @Override
    public List<Location> getAllLocations() {
        return (List<Location>) locationRepository.findAll();
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void deleteLocation(Integer id) {
        Location location = getLocationById(id);
        if (!personRepository.getPersonsByLocationId(id).isEmpty()) {
            throw new ConflictException("Location with id=" + id + " is used by persons. Reassign them first");
        }
        locationRepository.delete(location);
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void updateLocation(LocationRequestDto location, Integer id) {
        Location locationEntity = getLocationById(id);
        Location candidate = Location.builder()
                .x(location.getX())
                .y(location.getY())
                .z(location.getZ())
                .name(location.getName())
                .build();
        checkUniqueCoordinates(List.of(candidate), id);

        locationEntity.setX(location.getX());
        locationEntity.setY(location.getY());
        locationEntity.setZ(location.getZ());
        locationEntity.setName(location.getName());
        locationRepository.save(locationEntity);
    }

    @Override
    public List<Person> getRelatedPersons(Integer id) {
        return personRepository.getPersonsByLocationId(id);
    }

    @Override
    @Transactional
    public void loadLocations(List<@Valid LocationRequestDto> locations) {
        if (locations == null || locations.isEmpty()) return;

        List<Location> entities = locations.stream()
                .map(dto -> Location.builder()
                        .x(dto.getX())
                        .y(dto.getY())
                        .z(dto.getZ())
                        .name(dto.getName())
                        .build()
                ).toList();
        validateNewLocations(entities);
        locationRepository.saveAll(entities);
    }
}
