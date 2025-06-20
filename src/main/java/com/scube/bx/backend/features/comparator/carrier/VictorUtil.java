package com.scube.bx.backend.features.comparator.carrier;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public class VictorUtil {
    public static void setExtendedHealthCoupleRate(JsonNode quoteDetailsNode) {
        // Navigate to benefitPremiums.dentalCarePremium.family.rate
        JsonNode ehcFamilyRateNode = quoteDetailsNode
                .path("benefitPremiums")
                .path("extendedHealthPremium")
                .path("family")
                .path("rate");

        // Check if EHC family.rate exists and is not null
        if (ehcFamilyRateNode.isMissingNode() || ehcFamilyRateNode.isNull()) {
            log.error("The path benefitPremiums.extendedHealthPremium.family.rate is missing or null");
        } else {
            // Add benefitPremiums.dentalCarePremium.couple.rate with the same value
            JsonNode extendedHealthPremiumNode = quoteDetailsNode
                    .path("benefitPremiums")
                    .path("extendedHealthPremium");

            if (extendedHealthPremiumNode.isObject()) {
                ((ObjectNode) extendedHealthPremiumNode
                        .path("couple"))
                        .put("rate", ehcFamilyRateNode.asText());
            }
        }
    }

    public static void setDentalCoupleRate(JsonNode quoteDetailsNode) {
        // Navigate to benefitPremiums.dentalCarePremium.family.rate
        JsonNode dentalFamilyRateNode = quoteDetailsNode
                .path("benefitPremiums")
                .path("dentalCarePremium")
                .path("family")
                .path("rate");

        // Check if dental family.rate exists and is not null
        if (dentalFamilyRateNode.isMissingNode() || dentalFamilyRateNode.isNull()) {
            log.error("The path benefitPremiums.dentalCarePremium.family.rate is missing or null");
        } else {
            // Add benefitPremiums.dentalCarePremium.couple.rate with the same value
            JsonNode dentalCarePremiumNode = quoteDetailsNode
                    .path("benefitPremiums")
                    .path("dentalCarePremium");

            if (dentalCarePremiumNode.isObject()) {
                ((ObjectNode) dentalCarePremiumNode
                        .path("couple"))
                        .put("rate", dentalFamilyRateNode.asText());
            }
        }
    }
}
