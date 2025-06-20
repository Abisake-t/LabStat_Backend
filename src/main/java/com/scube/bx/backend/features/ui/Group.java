package com.scube.bx.backend.features.ui;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Group {
    private String friendly;
    private String groupName;
    private boolean hidden;
    private Integer displayOrder;
    private Boolean isGroup;
}
