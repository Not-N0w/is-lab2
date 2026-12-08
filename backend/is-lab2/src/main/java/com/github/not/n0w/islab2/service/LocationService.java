package com.github.not.n0w.islab2.service;

import com.github.not.n0w.islab2.model.core.Location;
import com.github.not.n0w.islab2.model.core.Person;
import com.github.not.n0w.islab2.model.dto.LocationRequestDto;

import java.util.List;

public interface LocationService {
    Integer createLocation(LocationRequestDto location);
    void deleteLocation(Integer id);
    void updateLocation(LocationRequestDto location, Integer id);
    void loadLocations(List<LocationRequestDto> locations);
    void validateNewLocations(List<Location> locations);

    List<Person> getRelatedPersons(Integer id);

    List<Location> getAllLocations();
    Location getLocationById(Integer id);
}
