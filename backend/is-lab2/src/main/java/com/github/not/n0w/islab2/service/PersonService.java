package com.github.not.n0w.islab2.service;

import com.github.not.n0w.islab2.model.core.LabWork;
import com.github.not.n0w.islab2.model.core.Person;
import com.github.not.n0w.islab2.model.dto.PersonRequestDto;

import java.util.List;

public interface PersonService {
    Integer createPerson(PersonRequestDto person);
    void deletePerson(Integer id, boolean isDeleteStrategy);
    void updatePerson(PersonRequestDto person, Integer id, boolean isDeleteStrategy);
    void loadPersons(List<PersonRequestDto> persons);
    void validateNewPersons(List<Person> persons);

    List<LabWork> getRelatedLabWorks(Integer id);

    List<Person> getAllPersons();
    Person getPersonById(Integer id);

    List<Person> getPersonsByLocationId(Integer id);
}
