package com.scube.bx.backend.features.user.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.scube.audit.auditable.services.AuditableEntityService;
import com.scube.auth.library.ITokenService;
import com.scube.auth.library.MyOpenIdClaimSet;
import com.scube.bx.backend.db.entity.User;
import com.scube.bx.backend.db.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService extends AuditableEntityService<Long, User, UserRepository> {
    private final ITokenService tokenService;

    public User getLoggedInUser() {
        return repository.findByUuidOrThrow(getLoggedInUserUuid());
    }

    public User getOrCreateUser() {
        var userinfo = tokenService.getLoggedInUserInfo();

        Optional<User> user = findByUuid(UUID.fromString(userinfo.getSubject()));
        if (user.isEmpty()) {
            return createUser(userinfo);
        }
        return user.get();
    }

    private User createUser(MyOpenIdClaimSet userInfo) {
        User newuser = new User();
        newuser.setUuid(UUID.fromString(userInfo.getSubject()));
        newuser.setEmail(userInfo.getEmail());
        newuser.setFirstName(userInfo.getGivenName());
        newuser.setLastName(userInfo.getFamilyName());
        newuser.setUsername(userInfo.getPreferredUsername());
        return save(newuser);
    }

    public UUID getLoggedInUserUuid() {
        return UUID.fromString(getLoggedInUserInfo().getSubject());
    }

    public MyOpenIdClaimSet getLoggedInUserInfo() {
        return tokenService.getLoggedInUserInfo();
    }

    public String getActiveTenant() {
        return (String) getLoggedInUserInfo().get("active_tenant");
    }

    public User updateSession(@NotNull UUID userUuid, @NotNull JsonNode jsonNode) {
        User user = findByUuidOrThrow(userUuid);
        user.setSession(jsonNode);
        return save(user);
    }

    public User updatePreferences(@NotNull UUID userUuid, @NotNull JsonNode jsonNode) {
        User user = findByUuidOrThrow(userUuid);
        user.setPreferences(jsonNode);
        return save(user);
    }
}
