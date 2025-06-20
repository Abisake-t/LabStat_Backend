package com.scube.bx.backend.features.user.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import com.scube.bx.backend.db.dto.AuditableEntityDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.writeTree;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class UserDTO extends AuditableEntityDto {
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private UUID uuid;
    private JsonNode session;
    private JsonNode preferences;

    @JsonIgnore
    public String getSessionAsString() {
        return writeTree(session);
    }

    @JsonIgnore
    public String getPreferencesAsString() {
        return writeTree(preferences);
    }
}
