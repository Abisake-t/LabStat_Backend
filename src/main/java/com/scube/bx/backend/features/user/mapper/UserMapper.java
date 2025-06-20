package com.scube.bx.backend.features.user.mapper;

import com.scube.bx.backend.db.entity.User;
import com.scube.bx.backend.features.comparator.proposal.ProposalMapper;
import com.scube.bx.backend.features.user.dto.UserDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ProposalMapper.class})
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Mapping(target = "session", expression = "java(source.getSessionAsJson())")
    @Mapping(target = "preferences", expression = "java(source.getPreferencesAsJson())")
    UserDTO toUserDTO(User source);
    List<UserDTO> toUserDTO(List<User> source);

    @Mapping(target = "session", expression = "java(source.getSessionAsString())")
    @Mapping(target = "preferences", expression = "java(source.getPreferencesAsString())")
    User toEntity(UserDTO source);
}