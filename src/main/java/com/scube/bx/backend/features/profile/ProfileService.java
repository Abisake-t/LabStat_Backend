package com.scube.bx.backend.features.profile;

import com.scube.bx.backend.features.comparator.customer.CustomerService;
import com.scube.bx.backend.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProfileService {
    private final CustomerService customerService;
    private final UserService userService;

    public IProfile get(ProfileType profileType, UUID profileUuid) {
        return switch (profileType) {
            case ProfileType.CUSTOMER -> customerService.findByUuidOrThrow(profileUuid);
            case ProfileType.USER -> userService.findByUuidOrThrow(profileUuid);
            default -> throw new IllegalArgumentException("Unknown entity type: " + profileType);
        };
    }
}
