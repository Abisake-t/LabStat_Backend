package com.scube.bx.backend.features.comparator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuoteAnalysis {
    private boolean hasMultipleClasses;
    private boolean hasMultiplePlans;
    private HashSet<String> classes;
    private HashSet<String> plans;
}
