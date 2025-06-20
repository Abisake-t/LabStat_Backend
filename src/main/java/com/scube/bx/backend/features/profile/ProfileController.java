package com.scube.bx.backend.features.profile;

import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("profile")
@Slf4j
@Validated
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    private final ProfileMapper profileMapper;

    @GetMapping("/user/{userUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Profile.GET_USER_PROFILE)
    public Object getUserProfile(@PathVariable UUID userUuid) {
        return profileMapper.toDto(profileService.get(ProfileType.USER, userUuid));
    }

    @GetMapping("/customer/{customerUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Profile.GET_CUSTOMER_PROFILE)
    public Object getCustomerProfile(@PathVariable UUID customerUuid) {
        return profileMapper.toDto(profileService.get(ProfileType.CUSTOMER, customerUuid));
    }
}


