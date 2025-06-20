package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.db.converter.HashMapToJsonConverter;
import com.scube.bx.backend.features.profile.IProfile;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.getMap;

@Entity
@Table(name = Customer.TABLE_NAME, indexes = {
        @Index(name = "idx_customer_name", columnList = "name")
})
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
public class Customer extends BaseEntity implements IProfile {
    public static final String TABLE_NAME = "customer";

    @Size(max = 255)
    private String name;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> details;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id DESC")
    private List<Proposal> proposals;

    private Boolean detailsConfirmed;
    private Boolean backendRtqExtraction;

    public void setDetailsFromObject(Object object) {
        this.details = getMap(object);
    }

    public void addProposal(Proposal proposal) {
        if (this.proposals == null) {
            this.proposals = new ArrayList<>();
        }
        proposal.setCustomer(this);
        this.proposals.add(proposal);
    }
}
