package com.scube.bx.backend.db.entity;

import com.scube.ai.lib.llm.LLMRequest;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = Inference.TABLE_NAME)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Audited
public class Inference extends Associable {
    public static final String TABLE_NAME = "inference";

    private UUID jobId;
    @Enumerated(EnumType.STRING)
    private Status status;
    @Size(max = 255)
    private String provider;
    @Size(max = 255)
    private String type;

    @Column(columnDefinition = "TEXT")
    private String prompt;

    @Column(columnDefinition = "TEXT")
    private String result;

    @Column(columnDefinition = "TEXT")
    private String exceptionDetails;

    @Size(max = 255)
    private String model;
    private BigDecimal temperature;
    @Column(name="top_p")
    private BigDecimal topP;
    private Integer maxTokens;
    @Column(name="top_k")
    private Integer topK;

    @Override
    public AssociationType getAssociationType() {
        return AssociationType.INFERENCE;
    }

    public enum Status {
        INFERENCE_STARTED,
        INFERENCE_COMPLETE,
        INFERENCE_FAILED
    }

    public boolean isComplete() {
        return status == Status.INFERENCE_COMPLETE;
    }

    public boolean isFailed() {
        return status == Status.INFERENCE_FAILED;
    }

    public static Inference of(LLMRequest llmRequest) {
        Inference inference = new Inference();
        inference.setStatus(Status.INFERENCE_STARTED);
        inference.setPrompt(llmRequest.systemAndUserPrompt());
        inference.setModel(llmRequest.getModel());
        inference.setTemperature(llmRequest.getTemperature());
        inference.setTopP(llmRequest.getTopP());
        inference.setMaxTokens(llmRequest.getMaxTokens());
        inference.setTopK(llmRequest.getTopK());
        return inference;
    }

    public LLMRequest.ChatHistoryItem asChatHistoryItem() {
        return new LLMRequest.ChatHistoryItem(prompt, result);
    }

    public List<LLMRequest.ChatHistoryItem> asChatHistory() {
        return new ArrayList<>(List.of(asChatHistoryItem()));
    }
}
