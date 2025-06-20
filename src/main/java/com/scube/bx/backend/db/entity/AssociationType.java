package com.scube.bx.backend.db.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssociationType {
    INFERENCE("inference"),
    QUOTE("quote");

    private final String value;
}