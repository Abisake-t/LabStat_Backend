package com.scube.bx.backend.features.comparator.rtq;

import java.io.Serializable;
import java.util.Map;

public record SheetData(String name, Map<String, Serializable> data) {
}
