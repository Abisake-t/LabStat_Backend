package com.scube.bx.backend.features.ui;

import com.scube.bx.backend.db.dto.AuditableEntityDto;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
public class UIFieldDTO extends AuditableEntityDto {
    @NotEmpty
    private String name;
    @NotEmpty
    private String friendly;
    private String type;
    private Boolean hidden;
    private Integer displayOrder;
    private String valueType;
    private Boolean required;
    private Boolean isGroup;
    private String parent;
    private List<String> tags;
}
