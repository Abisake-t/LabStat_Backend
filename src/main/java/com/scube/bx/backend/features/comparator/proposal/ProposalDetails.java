package com.scube.bx.backend.features.comparator.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.toCamelCase;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProposalDetails {
    @Valid
    @NotNull
    private CarrierInformation carrierInformation = new CarrierInformation();
    @Valid
    @NotNull
    private QuoteDetails quoteDetails = new QuoteDetails();

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class CarrierInformation {
        private String currentCarrier = "";
        private String howLongWithCurrentCarrier = "";
        private String previousCarrierIfLessThan3Years = "";
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class QuoteDetails {
        private String whyIsQuoteRequested = "";
        private String wcb = "";
        private String disabledEmployees = "";
        private String stopLossAmount = "";
        private String anyClaimsOverStopLoss = "";
        private String commission = "";
        private String ratesBlended = "";
    }

    public void convertCarriersToCamelCase() {
        if (carrierInformation != null) {
            carrierInformation.setCurrentCarrier(toCamelCase(carrierInformation.getCurrentCarrier()));
            carrierInformation.setPreviousCarrierIfLessThan3Years(toCamelCase(carrierInformation.getPreviousCarrierIfLessThan3Years()));
        }
    }
}