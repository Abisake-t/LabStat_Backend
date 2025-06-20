package com.scube.bx.backend.features.comparator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.scube.bx.backend.features.comparator.serialization.BigDecimalDeserializer;
import com.scube.bx.backend.features.comparator.serialization.IntegerDeserializer;
import com.scube.bx.backend.features.comparator.serialization.StringOrArrayToListDeserializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlanDetailsWithPremiumsV2 implements Serializable {
    @JsonDeserialize(using = StringOrArrayToListDeserializer.class)
    public List<String> deviations = new ArrayList<>();
    private Premiums benefitPremiums = new Premiums();
    private PlanDetails planDetails = new PlanDetails();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Premiums {
        private PremiumRow lifeInsurancePremium = new PremiumRow();
        private PremiumRow accidentalDeathAndDismembermentPremium = new PremiumRow();
        private PremiumRow dependentLifePremium = new PremiumRow();
        private PremiumRow longTermDisabilityPremium = new PremiumRow();
        private PremiumRowGroup extendedHealthPremium = new PremiumRowGroup();
        private PremiumRowGroup dentalCarePremium = new PremiumRowGroup();
        private PremiumRow criticalIllnessPremium = new PremiumRow();
        private PremiumRow employeeAssistancePremium = new PremiumRow();
        @JsonDeserialize(using = BigDecimalDeserializer.class)
        private BigDecimal totalMonthlyPremiums;
        @JsonDeserialize(using = BigDecimalDeserializer.class)
        private BigDecimal annualPremium;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PremiumRow {
        @JsonDeserialize(using = IntegerDeserializer.class)
        private Integer volume;
        @JsonDeserialize(using = BigDecimalDeserializer.class)
        private BigDecimal rate;
        @JsonDeserialize(using = BigDecimalDeserializer.class)
        private BigDecimal premium;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PremiumRowGroup {
        private PremiumRow single = new PremiumRow();
        private PremiumRow couple = new PremiumRow();
        private PremiumRow family = new PremiumRow();
    }
}
