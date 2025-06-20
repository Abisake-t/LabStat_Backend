package com.scube.bx.backend.db.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.bx.backend.db.converter.HashMapToJsonConverter;
import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Entity
@Table(name = EmployeeClassQuote.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
@Slf4j
public class EmployeeClassQuote extends BaseEntity {
    public static final String TABLE_NAME = "employee_class_quote";

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @ManyToOne
    @JoinColumn(name = "quote_id")
    private Quote quote;

    @ManyToOne
    @JoinColumn(name = "employee_class_id")
    private EmployeeClass employeeClass;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(columnDefinition = "TEXT")
    private String exceptionDetails;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> quoteDetails;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> formattedQuoteDetails;

    @SneakyThrows
    public BigDecimal getTotalMonthlyPremiums() {
        return Optional.ofNullable(quoteDetails)
                .map(qd -> {
                    JsonNode root = new ObjectMapper().valueToTree(qd);
                    JsonNode totalMonthlyPremiumsNode = root
                            .path("benefitPremiums")
                            .path("totalMonthlyPremiums");

                    if (totalMonthlyPremiumsNode.isNumber()) {
                        return totalMonthlyPremiumsNode.decimalValue();
                    }
                    return null;
                })
                .orElse(BigDecimal.ZERO);
    }



    private Instant inferenceStartTs;
    private Instant inferenceCompleteTs;

    public EmployeeClassQuote(EmployeeClass employeeClass, Quote quote) {
        employeeClass.addEmployeeClassQuote(this);
        quote.addEmployeeClassQuote(this);
    }

    public enum Status {
        ACCEPTED,
        INFERENCE_STARTED,
        INFERENCE_COMPLETE,
        INFERENCE_FAILED
    }

    public boolean isFailed() {
        return this.status == Status.INFERENCE_FAILED;
    }
}
