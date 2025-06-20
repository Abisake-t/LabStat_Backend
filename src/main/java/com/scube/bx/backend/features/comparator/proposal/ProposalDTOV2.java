package com.scube.bx.backend.features.comparator.proposal;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import com.scube.bx.backend.db.entity.Proposal;
import com.scube.bx.backend.features.comparator.carrier.CarrierDTONoPrompts;
import com.scube.bx.backend.features.comparator.plan.PlanDTOWithUIFields;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class ProposalDTOV2 extends AuditableEntityDto {
    private List<PlanDTOWithUIFields> plans;
    private ProposalDTOV2.CustomerDTO customer;
    private UUID uuid;
    private String proposalId;
    private Proposal.Status status;
    private ProposalDetails proposalDetails;
    private List<CarrierDTONoPrompts> suggestedCarriers;
    private Boolean detailsConfirmed;
    private Boolean backendRtqExtraction;

    @Data
    @AllArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class CustomerDTO extends AuditableEntityDto {
        @JsonIgnore
        private Map<String, Serializable> details;
        private UUID uuid;

        @JsonAnyGetter
        public Map<String, Serializable> flatMapDetails() {
            return details;
        }
    }
}
