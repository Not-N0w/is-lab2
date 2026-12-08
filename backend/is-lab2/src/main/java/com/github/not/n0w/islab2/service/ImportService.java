package com.github.not.n0w.islab2.service;

import com.github.not.n0w.islab2.model.core.ImportItem;
import com.github.not.n0w.islab2.model.dto.ImportItemDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImportService {
    void importFile(MultipartFile file, String username);
    void recordFailedImport(String username);
    List<ImportItemDto> getHistoryByUsername(String username);
}
