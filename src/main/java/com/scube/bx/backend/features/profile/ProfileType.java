package com.scube.bx.backend.features.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProfileType {
    USER("user"),
    CUSTOMER("customer");

    private final String value;
}
