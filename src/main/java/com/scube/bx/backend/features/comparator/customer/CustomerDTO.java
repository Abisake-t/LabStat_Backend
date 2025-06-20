package com.scube.bx.backend.features.comparator.customer;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import com.scube.bx.backend.features.comparator.proposal.ProposalDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CustomerDTO extends AuditableEntityDto implements ICustomerDTO {
    @JsonIgnore
    private Map<String, Serializable> details;
    private List<ProposalDTO> proposals;
    private UUID uuid;
    private Boolean detailsConfirmed;
    private Boolean backendRtqExtraction;

    @JsonAnyGetter
    public Map<String, Serializable> flatMapDetails() {
        return details;
    }
}
