package com.github.not.n0w.islab2.model.dto;

import com.github.not.n0w.islab2.model.core.ImportStatus;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ImportItemDto {
    private Integer id;
    private ImportStatus status;
    private Integer objectsCount;
    private String username;
}
