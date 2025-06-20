package com.scube.bx.backend.db.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.scube.bx.backend.features.comparator.carrier.CarrierDTONoPrompts;
import com.scube.bx.backend.features.comparator.proposal.ProposalDetails;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.util.*;
import java.util.stream.Collectors;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.readValue;
import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.writeValueAsString;
import static io.micrometer.common.util.StringUtils.isEmpty;

@Entity
@Table(name = Proposal.TABLE_NAME)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Proposal extends BaseEntity {
    public static final String TABLE_NAME = "proposal";

    @OneToMany(mappedBy = "proposal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Plan> plans;

    @Size(max = 255)
    private String name;

    @Column(nullable = false, unique = true)
    @Size(max = 255)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private Status status;

    private UUID rtqFileUuid;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String proposalDetails;

    private Boolean detailsConfirmed;
    private Boolean backendRtqExtraction;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String suggestedCarriers;

    public ProposalDetails getProposalDetailsAsObject() {
        return isEmpty(proposalDetails)
                ? new ProposalDetails()
                : readValue(proposalDetails, ProposalDetails.class);
    }

    public void setProposalDetails(ProposalDetails proposalDetails) {
        this.proposalDetails = writeValueAsString(proposalDetails);
    }

    public List<CarrierDTONoPrompts> getSuggestCarriersAsObject() {
        return isEmpty(suggestedCarriers)
                ? new ArrayList<>()
                : readValue(suggestedCarriers, new TypeReference<>(){});
    }

    public void setSuggestedCarriers(List<CarrierDTONoPrompts> suggestedCarriers) {
        this.suggestedCarriers = writeValueAsString(suggestedCarriers);
    }

    public void addPlans(Collection<Plan> plans) {
        if (this.plans == null) {
            this.plans = new ArrayList<>();
        }

        for (Plan plan : plans) {
            plan.setProposal(this);
            this.plans.add(plan);
        }
    }

    public void addPlan(Plan plan) {
        if (this.plans == null) {
            this.plans = new ArrayList<>();
        }

        plan.setProposal(this);
        this.plans.add(plan);
    }

    public enum Status {
        OPEN,
        CLOSED;
    }

    public Plan getMainPlan() {
        return getPlans().stream().filter(p -> p.isMain()).findFirst().orElseThrow();
    }

    public Set<UUID> getAllDocumentUuids() {
        Set<UUID> allUuids = new HashSet<>(getQuoteDocumentUuids());
        UUID rtqUuid = getRtqFileUuid();
        if (rtqUuid != null) {
            allUuids.add(rtqUuid);
        }
        return allUuids;
    }

    public Set<UUID> getQuoteDocumentUuids() {
        return getPlans().stream()
                .flatMap(p -> p.getQuotes().stream())
                .flatMap(q -> q.getDocuments().stream())
                .map(d -> d.getDocumentStorageUuid())
                .collect(Collectors.toSet());
    }

    public String zipName() {
        return customer.getName() + getId() + ".zip";
    }
}
