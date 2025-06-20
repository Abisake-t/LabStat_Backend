package com.scube.bx.backend.features.comparator.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanPatchRequest(Map<String, Serializable> rtq, String name, String friendly) {}
