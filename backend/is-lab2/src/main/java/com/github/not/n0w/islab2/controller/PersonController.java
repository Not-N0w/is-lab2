package com.github.not.n0w.islab2.controller;

import com.github.not.n0w.islab2.model.core.Person;
import com.github.not.n0w.islab2.model.dto.PersonRequestDto;
import com.github.not.n0w.islab2.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {
    private final PersonService personService;

    @GetMapping("/all")
    public List<Person> getAllPersons() {
        return personService.getAllPersons();
    }

    @PostMapping("/create")
    public ResponseEntity<Integer> addPerson(@Valid @RequestBody PersonRequestDto personRequestDto) {
        var createdId = personService.createPerson(personRequestDto);
        return ResponseEntity.ok(createdId);
    }

    @PatchMapping("/update/{id}")
    public void updatePerson(@Valid @RequestBody PersonRequestDto personRequestDto,
                             @PathVariable("id") Integer id,
                             @RequestParam(name = "strategy", defaultValue = "pass") String strategy) {
        personService.updatePerson(personRequestDto, id, "delete".equals(strategy));
    }

    @GetMapping("/{id}")
    public Person getPersonById(@PathVariable("id") Integer id) {
        return personService.getPersonById(id);
    }

    @DeleteMapping("/delete/{id}")
    public void deleterPerson(@PathVariable("id") Integer id,
                              @RequestParam(name = "strategy", defaultValue = "pass") String strategy) {
        personService.deletePerson(id, strategy.equals("delete"));
    }

    @GetMapping("/by-location")
    public List<Person> getPersonsByLocation(@RequestParam("locationId") Integer locationId) {
        return personService.getPersonsByLocationId(locationId);
    }
}
