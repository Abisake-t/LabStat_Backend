package com.scube.bx.backend.features.profile;

import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.db.entity.User;
import com.scube.bx.backend.features.comparator.customer.CustomerMapper;
import com.scube.bx.backend.features.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ProfileMapper {
    private final UserMapper userMapper;
    private final CustomerMapper customerMapper;

    public Object toDto(IProfile profile) {
        return switch (profile) {
            case Customer customer -> customerMapper.toDTO(customer);
            case User user -> userMapper.toUserDTO(user);
            default -> throw new IllegalArgumentException("Unknown profile type: " + profile.getClass());
        };
    }
}
