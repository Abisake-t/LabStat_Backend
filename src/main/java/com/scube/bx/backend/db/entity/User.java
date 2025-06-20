package com.scube.bx.backend.db.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.scube.bx.backend.features.profile.IProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.readTree;
import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.writeTree;

@Entity
@Table(name = User.TABLE_NAME)
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Audited
public class User extends BaseEntity implements IProfile {
    public static final String TABLE_NAME = "users";

    @Size(max = 255)
    private String firstName;
    @Size(max = 255)
    private String lastName;
    @Size(max = 255)
    private String email;
    @Size(max = 255)
    private String username;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String session;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String preferences;

    public JsonNode getSessionAsJson() {
        return readTree(session);
    }

    public void setSession(JsonNode jsonNode) {
        this.session = writeTree(jsonNode);
    }

    public JsonNode getPreferencesAsJson() {
        return readTree(preferences);
    }

    public void setPreferences(JsonNode jsonNode) {
        this.preferences = writeTree(jsonNode);
    }
}
