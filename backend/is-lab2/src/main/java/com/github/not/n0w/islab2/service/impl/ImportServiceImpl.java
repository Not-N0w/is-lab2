package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.exception.ImportException;
import com.github.not.n0w.islab2.model.ImportFileContent;
import com.github.not.n0w.islab2.model.dto.ImportItemDto;
import com.github.not.n0w.islab2.model.user.Role;
import com.github.not.n0w.islab2.model.user.UserEntity;
import com.github.not.n0w.islab2.model.core.ImportItem;
import com.github.not.n0w.islab2.model.core.ImportStatus;
import com.github.not.n0w.islab2.repository.ImportItemRepository;
import com.github.not.n0w.islab2.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportServiceImpl implements ImportService {
    private final LabWorkService labWorkService;
    private final PersonService personService;
    private final DisciplineService disciplineService;
    private final CoordinatesService coordinatesService;
    private final LocationService locationService;
    private final UserService userService;
    private final ImportItemRepository importItemRepository;
    private final Validator validator;

    private void saveImportItem(String username, ImportFileContent content, boolean isSuccess) {
        UserEntity user = userService.getUserByUsername(username);
        Integer count = (content != null ? content.getCount() : Integer.valueOf(0));

        ImportItem importItem = ImportItem.builder()
                .user(user)
                .objectsCount(count)
                .status(isSuccess ? ImportStatus.SUCCESS : ImportStatus.FAILED)
                .build();

        importItemRepository.save(importItem);
    }

    private void validate(ImportFileContent content) {
        Set<ConstraintViolation<ImportFileContent>> violations = validator.validate(content);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));

            throw new ImportException(message);
        }
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void importFile(MultipartFile file, String username) {
        String data;
        try {
            data = new String(file.getBytes(), StandardCharsets.UTF_8);
            log.info("File content: {}", data);
        } catch (IOException e) {
            throw new ImportException("Cannot parse yaml file");
        }

        ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
        ImportFileContent content;

        try {
            content = objectMapper.readValue(data, ImportFileContent.class);
        }
        catch (Exception e) {
            throw new ImportException("Invalid yaml file format.");
        }

        validate(content);

        if(content.getCount().equals(0)) {
            throw new ImportException("No objects to import");
        }


        labWorkService.loadLabWorks(content.getLabWorks());
        personService.loadPersons(content.getPersons());
        locationService.loadLocations(content.getLocations());
        coordinatesService.loadCoordinates(content.getCoordinates());
        disciplineService.loadDisciplines(content.getDisciplines());

        saveImportItem(username, content, true);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailedImport(String username) {
        saveImportItem(username, null, false);
    }

    private ImportItemDto mapImportItemToDto(ImportItem e) {
        return ImportItemDto.builder()
                .id(e.getId())
                .username(e.getUser().getUsername())
                .status(e.getStatus())
                .objectsCount(e.getObjectsCount())
                .build();
    }

    @Override
    public List<ImportItemDto> getHistoryByUsername(String username) {
        UserEntity user = userService.getUserByUsername(username);

        if (user.getRoles().contains(Role.ROLE_ADMIN)) {
            return StreamSupport.stream(importItemRepository.findAll().spliterator(), false)
                    .map(this::mapImportItemToDto)
                    .toList();
        }

        return importItemRepository.findAllByUser_Id(user.getId()).stream()
                .map(this::mapImportItemToDto)
                .toList();
    }

}
