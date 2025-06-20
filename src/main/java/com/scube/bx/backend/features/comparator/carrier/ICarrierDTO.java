package com.scube.bx.backend.features.comparator.carrier;

import com.scube.bx.backend.features.inference.prompt.CreatePromptRequest;

import java.util.List;
import java.util.UUID;

public interface ICarrierDTO {
    List<String> getPromptNames();
    List<UUID> getPromptUuids();
    List<CreatePromptRequest> getPrompts();
}
