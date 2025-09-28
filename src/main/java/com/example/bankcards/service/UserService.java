package com.example.bankcards.service;

import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Roles;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Status;
import com.example.bankcards.entity.model.UserFilterModel;
import com.example.bankcards.exeption.JwtAuthenticationException;
import com.example.bankcards.exeption.OperationNotAllowedException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.repository.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final static String ROLE_ADMIN = "ROLE_ADMIN";
    private final static String ROLE_USER = "ROLE_USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    public UserDto register(UserDto userDto, BCryptPasswordEncoder passwordEncoder) {
        if (userRepository.existsByUsernameOrEmail(userDto.getUsername(), userDto.getEmail())) {
            throw new JwtAuthenticationException(
                    MessageFormat.format("User with username {0} or email {1} already exists",
                            userDto.getUsername(), userDto.getEmail())
            );
        }
        User user = new User();
        Roles roleUser = roleRepository.findByName(ROLE_USER);
        List<Roles> userRoles = new ArrayList<>();
        userRoles.add(roleUser);

        List<Roles> roleAdmin = userDto.getRoles().stream()
                .filter(Objects::nonNull)
                .filter(role -> StringUtils.equals(role, ROLE_ADMIN))
                .map(role -> roleRepository.findByName(ROLE_ADMIN))
                .toList();

        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setMiddleName(userDto.getMiddleName());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRoles(CollectionUtils.isNotEmpty(roleAdmin) ? roleAdmin : userRoles);
        user.setStatus(Status.ACTIVE);

        log.info("IN register user {}  by username: {}", userDto, userDto.getUsername());
        return userMapper.toDto(userRepository.save(user));
    }

    public Page<User> filter(UserFilterModel filterModel) {
        return userRepository.findAll(
                UserSpecification.withFilter(filterModel),
                filterModel.getPage().toPageRequest()
        );
    }

    public UserDto findByUsername(String username) {
        User user = userRepository.findByUsername(username);
        UserDto result = userMapper.toDto(user);
        log.info("IN findByUsername - user {} found by username: {}", result, username);
        return result;
    }

    public UserDto findById(Long id) {
        User user = userRepository.findById(id).orElse(null);
        UserDto result = userMapper.toDto(user);
        if (result == null) {
            log.warn("IN findById - no user found by id: {}", id);
            return null;
        }

        log.info("IN findById - user; {} found by id: {}", result, id);
        return result;
    }

    public UserDto update(Long id, UserDto userDto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new OperationNotAllowedException("User not found with id: " + id));

        existingUser.setUsername(userDto.getUsername());
        existingUser.setFirstName(userDto.getFirstName());
        existingUser.setLastName(userDto.getLastName());
        existingUser.setEmail(userDto.getEmail());

        if (CollectionUtils.isNotEmpty(userDto.getRoles())) {
            List<Roles> roles = userDto.getRoles().stream()
                    .filter(Objects::nonNull)
                    .map(roleRepository::findByName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            existingUser.setRoles(roles);
        }

        User updatedUser = userRepository.save(existingUser); // Сохраняем существующего пользователя, а не маппим из DTO
        log.info("IN update - user; {} found by id: {}", updatedUser, id);
        return userMapper.toDto(updatedUser);
    }

    public boolean isAdmin(Long userId) {
        UserDto user = findById(userId);
        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return false;
        }
        return user.getRoles().stream()
                .anyMatch(role -> StringUtils.equals(role, ROLE_ADMIN));
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new OperationNotAllowedException(
                    MessageFormat.format("User cant be deleted by id={0}", id));
        }
        userRepository.deleteById(id);
        log.info("IN delete - user with id: {} successfully deleted", id);
    }

}
