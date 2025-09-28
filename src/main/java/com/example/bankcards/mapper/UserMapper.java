package com.example.bankcards.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Roles;
import com.example.bankcards.entity.User;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    @Mapping(target = "roles", source = "roles", qualifiedByName = "rolesToStrings")
    UserDto toDto(User user);

    @Mapping(target = "roles", source = "roles", qualifiedByName = "stringsToRoles")
    User toEntity(UserDto userDto);

    Set<UserDto> toDtoSet(List<User> users);

    @Named("roleToString")
    default String roleToString(Roles roles) {
        return roles != null ? roles.getName() : null;
    }

    @Named("stringToRole")
    default Roles stringToRole(String role) {
        return role != null ? new Roles(role) : null;
    }

    @Named("rolesToStrings")
    default List<String> rolesToStrings(List<Roles> roles) {
        return roles != null ?
                roles.stream()
                        .map(this::roleToString)
                        .collect(Collectors.toList()) :
                null;
    }

    @Named("stringsToRoles")
    default List<Roles> stringsToRoles(List<String> roles) {
        return roles != null ?
                roles.stream()
                        .map(this::stringToRole)
                        .collect(Collectors.toList()) :
                null;
    }
}