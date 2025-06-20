package com.scube.bx.backend.features.user.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.scube.bx.backend.features.permissions.Permissions;
import com.scube.bx.backend.features.user.dto.UserDTO;
import com.scube.bx.backend.features.user.mapper.UserMapper;
import com.scube.bx.backend.features.user.service.UserService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("user")
@Slf4j
@Validated
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.User.GET)
    public UserDTO get() {
        return userMapper.toUserDTO(userService.getOrCreateUser());
    }

    @PutMapping("/{userUuid}/session")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.User.GET)
    public UserDTO session(@NotNull @PathVariable("userUuid") UUID userUuid, @RequestBody @NotNull JsonNode session) {
        return userMapper.toUserDTO(userService.updateSession(userUuid, session));
    }

    @PutMapping("/{userUuid}/preferences")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.User.GET)
    public UserDTO preferences(@NotNull @PathVariable("userUuid") UUID userUuid, @RequestBody @NotNull JsonNode prefs) {
        return userMapper.toUserDTO(userService.updatePreferences(userUuid, prefs));
    }
}
