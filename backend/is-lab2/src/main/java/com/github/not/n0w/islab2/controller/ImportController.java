package com.github.not.n0w.islab2.controller;

import com.github.not.n0w.islab2.model.core.ImportItem;
import com.github.not.n0w.islab2.model.dto.ImportItemDto;
import com.github.not.n0w.islab2.model.user.Role;
import com.github.not.n0w.islab2.service.ImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {
    private final ImportService importService;

    @PostMapping
    public ResponseEntity<String> loadObjects(
            @RequestParam("file") MultipartFile file,
            Principal principal
    ) {
        try {
            importService.importFile(file, principal.getName());
            return ResponseEntity.ok("loaded successfully");
        } catch (RuntimeException e) {
            importService.recordFailedImport(principal.getName());
            throw e;
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<ImportItemDto>> getHistory(
            Principal principal
    ) {
        return ResponseEntity.ok(
                importService.getHistoryByUsername(principal.getName())
        );
    }

}
