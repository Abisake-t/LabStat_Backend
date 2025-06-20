package com.scube.bx.backend.db.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.readTree;
import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.writeValueAsString;

@Entity
@Table(name = Carrier.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Carrier extends BaseEntity {
    public static final String TABLE_NAME = "carrier";

    @Column(unique = true)
    @Size(max = 255)
    private String name;

    @Size(max = 255)
    private String description;

    @Column(columnDefinition = "jsonb", nullable = false)
    @ColumnTransformer(write = "?::jsonb")
    private String defaultValues;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(
            name = "carrier_prompt",
            joinColumns = @JoinColumn(name = "carrier_id"),
            inverseJoinColumns = @JoinColumn(name = "prompt_id")
    )
    private List<Prompt> prompts = new ArrayList<>();

    public void setDefaultValues(JsonNode jsonNode) {
        this.defaultValues = writeValueAsString(jsonNode);
    }

    public JsonNode getDefaultValuesAsJsonNode() {
        return readTree(defaultValues);
    }
}
