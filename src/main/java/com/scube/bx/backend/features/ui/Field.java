package com.scube.bx.backend.features.ui;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Field {
    private String name;
    private String friendly;
    private String type;
    private boolean hidden;
    private Integer displayOrder;
    private String valueType;
    private boolean required;
    private Boolean isGroup;
}
