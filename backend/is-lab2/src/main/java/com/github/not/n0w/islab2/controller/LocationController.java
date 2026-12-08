package com.github.not.n0w.islab2.controller;

import com.github.not.n0w.islab2.model.core.Location;
import com.github.not.n0w.islab2.model.dto.LocationRequestDto;
import com.github.not.n0w.islab2.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {
    private final LocationService locationService;

    @GetMapping("/all")
    public List<Location> getAllLocations() {
        return locationService.getAllLocations();
    }

    @PostMapping("/create")
    public ResponseEntity<Integer> createLocation(@Valid @RequestBody LocationRequestDto locationDto) {
        var createdId = locationService.createLocation(locationDto);
        return ResponseEntity.ok(createdId);
    }

    @PatchMapping("/update/{id}")
    public void updateLocation(@Valid @RequestBody LocationRequestDto locationDto, @PathVariable("id") Integer id) {
        locationService.updateLocation(locationDto, id);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteLocation(@PathVariable("id") Integer id) {
        locationService.deleteLocation(id);
    }

    @GetMapping("/{id}")
    public Location getLocationById(@PathVariable("id") Integer id) {
        return locationService.getLocationById(id);
    }
}
