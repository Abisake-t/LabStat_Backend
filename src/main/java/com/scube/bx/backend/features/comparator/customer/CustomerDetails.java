package com.scube.bx.backend.features.comparator.customer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerDetails {
    @NotEmpty
    private String agentName;
    @NotEmpty
    private String nameOfCompany;
    private String date;
    private String address;
    private String natureOfBusiness;
    private String howLongInBusiness;
}
