package com.github.not.n0w.islab2.controller;

import com.github.not.n0w.islab2.model.core.Coordinates;
import com.github.not.n0w.islab2.model.dto.CoordinatesRequestDto;
import com.github.not.n0w.islab2.service.CoordinatesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/coordinates")
@RequiredArgsConstructor
public class CoordinatesController {
    private final CoordinatesService coordinatesService;

    @GetMapping("/all")
    public List<Coordinates> getAllCoordinates() {
        return coordinatesService.getAllCoordinates();
    }

    @PostMapping("/create")
    public ResponseEntity<Integer> createCoordinates(@Valid @RequestBody CoordinatesRequestDto coordinatesDto) {
        var createdId = coordinatesService.createCoordinates(coordinatesDto);
        return ResponseEntity.ok(createdId);
    }

    @PatchMapping("/update/{id}")
    public void updateCoordinates(@Valid @RequestBody CoordinatesRequestDto coordinatesDto, @PathVariable("id") Integer id) {
        coordinatesService.updateCoordinates(coordinatesDto, id);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteCoordinates(@PathVariable("id") Integer id) {
        coordinatesService.deleteCoordinates(id);
    }

    @GetMapping("/{id}")
    public Coordinates getCoordinatesById(@PathVariable("id") Integer id) {
        return coordinatesService.getCoordinatesById(id);
    }

}
