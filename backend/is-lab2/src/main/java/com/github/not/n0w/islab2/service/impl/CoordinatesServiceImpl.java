package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.exception.ConflictException;
import com.github.not.n0w.islab2.exception.NotFoundException;
import com.github.not.n0w.islab2.model.core.Coordinates;
import com.github.not.n0w.islab2.model.core.LabWork;
import com.github.not.n0w.islab2.model.dto.CoordinatesRequestDto;
import com.github.not.n0w.islab2.repository.CoordinatesRepository;
import com.github.not.n0w.islab2.repository.LabWorkRepository;
import com.github.not.n0w.islab2.service.CoordinatesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CoordinatesServiceImpl implements CoordinatesService {
    private final CoordinatesRepository coordinatesRepository;
    private final LabWorkRepository labWorkRepository;

    @Override
    @Transactional
    public Integer createCoordinates(CoordinatesRequestDto dto) {
        Coordinates coordinates = Coordinates.builder()
                .x(dto.getX())
                .y(dto.getY())
                .build();
        return coordinatesRepository.save(coordinates).getId();
    }

    @Override
    public Coordinates getCoordinatesById(Integer id) {
        return coordinatesRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Coordinates with id=" + id + " not found"));
    }

    @Override
    public List<Coordinates> getAllCoordinates() {
        return (List<Coordinates>) coordinatesRepository.findAll();
    }

    @Override
    public List<LabWork> getRelatedLabWorks(Integer id) {
        return labWorkRepository.findAllByCoordinates_Id(id);
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void deleteCoordinates(Integer id) {
        Coordinates coordinates = getCoordinatesById(id);
        if (labWorkRepository.existsLabWorkByCoordinates_Id(id)) {
            throw new ConflictException("Coordinates with id=" + id + " are used by lab works. Reassign them first");
        }
        coordinatesRepository.delete(coordinates);
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void updateCoordinates(CoordinatesRequestDto dto, Integer id) {
        Coordinates coordinates = getCoordinatesById(id);
        coordinates.setX(dto.getX());
        coordinates.setY(dto.getY());
    }

    @Override
    @Transactional
    public void loadCoordinates(List<@Valid CoordinatesRequestDto> coordinates) {
        if(coordinates == null || coordinates.isEmpty()) return;

        List<Coordinates> entities = coordinates.stream()
                .map(dto -> Coordinates.builder()
                        .x(dto.getX())
                        .y(dto.getY())
                        .build())
                .toList();
        coordinatesRepository.saveAll(entities);
    }
}