package com.github.not.n0w.islab2.model;

import com.github.not.n0w.islab2.model.core.Location;
import com.github.not.n0w.islab2.model.dto.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ImportFileContent {
    @Valid
    private List<LabWorkRequestDto> labWorks;

    @Valid
    private List<PersonRequestDto> persons;

    @Valid
    private List<CoordinatesRequestDto> coordinates;

    @Valid
    private List<LocationRequestDto> locations;

    @Valid
    private List<DisciplineRequestDto> disciplines;

    public Integer getCount() {
        return (labWorks == null ? 0 : labWorks.size())
                + (persons == null ? 0 : persons.size())
                + (coordinates == null ? 0 : coordinates.size())
                + (locations == null ? 0 : locations.size())
                + (disciplines == null ? 0 : disciplines.size());
    }
}