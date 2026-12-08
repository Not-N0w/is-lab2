package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.exception.ConflictException;
import com.github.not.n0w.islab2.exception.NotFoundException;
import com.github.not.n0w.islab2.model.core.Discipline;
import com.github.not.n0w.islab2.model.core.LabWork;
import com.github.not.n0w.islab2.model.dto.DisciplineRequestDto;
import com.github.not.n0w.islab2.repository.DisciplineRepository;
import com.github.not.n0w.islab2.repository.LabWorkRepository;
import com.github.not.n0w.islab2.service.DisciplineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisciplineServiceImpl implements DisciplineService {
    private final DisciplineRepository disciplineRepository;
    private final LabWorkRepository labWorkRepository;

    @Override
    @Transactional
    public Integer createDiscipline(DisciplineRequestDto dto) {
        Discipline discipline = Discipline.builder()
                .name(dto.getName())
                .practiceHours(dto.getPracticeHours())
                .build();
        return disciplineRepository.save(discipline).getId();
    }

    @Override
    public Discipline getDisciplineById(Integer id) {
        return disciplineRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Discipline with id=" + id + " not found"));
    }

    @Override
    public List<Discipline> getAllDisciplines() {
        return (List<Discipline>) disciplineRepository.findAll();
    }

    @Override
    public List<LabWork> getRelatedLabWorks(Integer id) {
        return labWorkRepository.findAllByDiscipline_Id(id);
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void deleteDiscipline(Integer id) {
        Discipline discipline = getDisciplineById(id);
        if (labWorkRepository.existsLabWorkByDiscipline_Id(id)) {
            throw new ConflictException("Discipline with id=" + id + " is used by lab works. Reassign them first");
        }
        disciplineRepository.delete(discipline);
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void updateDiscipline(DisciplineRequestDto dto, Integer id) {
        Discipline discipline = getDisciplineById(id);
        discipline.setName(dto.getName());
        discipline.setPracticeHours(dto.getPracticeHours());
    }

    @Override
    @Transactional
    public void loadDisciplines(List<@Valid DisciplineRequestDto> disciplines) {
        if(disciplines == null || disciplines.isEmpty()) return;

        List<Discipline> entities = disciplines.stream()
                .map(dto -> Discipline.builder()
                        .name(dto.getName())
                        .practiceHours(dto.getPracticeHours())
                        .build()
                ).toList();
        disciplineRepository.saveAll(entities);
    }
}