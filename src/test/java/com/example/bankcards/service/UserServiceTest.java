package com.example.bankcards.service;

import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Roles;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Status;
import com.example.bankcards.entity.model.PageModel;
import com.example.bankcards.entity.model.UserFilterModel;
import com.example.bankcards.exeption.JwtAuthenticationException;
import com.example.bankcards.exeption.OperationNotAllowedException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserDto testUserDto;
    private Roles userRole;
    private Roles adminRole;

    @BeforeEach
    void setUp() {
        userRole = new Roles();
        userRole.setName("ROLE_USER");

        adminRole = new Roles();
        adminRole.setName("ROLE_ADMIN");

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("password");
        testUser.setEmail("test@example.com");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setStatus(Status.ACTIVE);
        testUser.setRoles(Arrays.asList(userRole));

        testUserDto = new UserDto();
        testUserDto.setId(1L);
        testUserDto.setUsername("testuser");
        testUserDto.setPassword("password"); // незакодированный пароль
        testUserDto.setEmail("test@example.com");
        testUserDto.setFirstName("John");
        testUserDto.setLastName("Doe");
        testUserDto.setRoles(Arrays.asList("ROLE_USER"));
    }

    @Test
    void register_WhenUserDoesNotExist_ShouldRegisterSuccessfully() {
        when(userRepository.existsByUsernameOrEmail(anyString(), anyString())).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(userRole);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        UserDto result = userService.register(testUserDto, passwordEncoder);

        assertNotNull(result);
        assertEquals(testUserDto.getUsername(), result.getUsername());
        assertEquals(testUserDto.getEmail(), result.getEmail());

        verify(userRepository).existsByUsernameOrEmail(testUserDto.getUsername(), testUserDto.getEmail());
        verify(roleRepository).findByName("ROLE_USER");
        verify(passwordEncoder).encode(testUserDto.getPassword());
        verify(userRepository).save(any(User.class));
        verify(userMapper).toDto(any(User.class));
    }


    @Test
    void register_WhenUserExists_ShouldThrowException() {
        when(userRepository.existsByUsernameOrEmail(anyString(), anyString())).thenReturn(true);

        JwtAuthenticationException exception = assertThrows(JwtAuthenticationException.class,
                () -> userService.register(testUserDto, passwordEncoder));

        assertTrue(exception.getMessage().contains("already exists"));
        verify(userRepository, never()).save(any(User.class));
        verify(roleRepository, never()).findByName(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void findByUsername_WhenUserExists_ShouldReturnUserDto() {
        when(userRepository.findByUsername(anyString())).thenReturn(testUser);
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        UserDto result = userService.findByUsername("testuser");

        assertNotNull(result);
        assertEquals(testUserDto.getUsername(), result.getUsername());
        verify(userRepository).findByUsername("testuser");
        verify(userMapper).toDto(testUser);
    }

    @Test
    void findById_WhenUserExists_ShouldReturnUserDto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        UserDto result = userService.findById(1L);

        assertNotNull(result);
        assertEquals(testUserDto.getId(), result.getId());
        verify(userRepository).findById(1L);
        verify(userMapper).toDto(testUser);
    }

    @Test
    void findById_WhenUserNotExists_ShouldReturnNull() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserDto result = userService.findById(1L);

        assertNull(result);
        verify(userRepository).findById(1L);
        verify(userMapper, never()).toDto(any(User.class));
    }

    @Test
    void isAdmin_WhenUserHasAdminRole_ShouldReturnTrue() {
        testUser.setRoles(Arrays.asList(userRole, adminRole));
        UserDto userDtoWithAdmin = new UserDto();
        userDtoWithAdmin.setId(1L);
        userDtoWithAdmin.setRoles(Arrays.asList("ROLE_USER", "ROLE_ADMIN"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(testUser)).thenReturn(userDtoWithAdmin);

        boolean result = userService.isAdmin(1L);

        assertTrue(result);
        verify(userRepository).findById(1L);
        verify(userMapper).toDto(testUser);
    }

    @Test
    void isAdmin_WhenUserDoesNotHaveAdminRole_ShouldReturnFalse() {
        testUser.setRoles(Arrays.asList(userRole));
        UserDto userDtoWithoutAdmin = new UserDto();
        userDtoWithoutAdmin.setId(1L);
        userDtoWithoutAdmin.setRoles(Arrays.asList("ROLE_USER"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(testUser)).thenReturn(userDtoWithoutAdmin);

        boolean result = userService.isAdmin(1L);

        assertFalse(result);
        verify(userRepository).findById(1L);
        verify(userMapper).toDto(testUser);
    }

    @Test
    void isAdmin_WhenUserNotFound_ShouldReturnFalse() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = userService.isAdmin(1L);

        assertFalse(result);
        verify(userRepository).findById(1L);
        verify(userMapper, never()).toDto(any(User.class));
    }

    @Test
    void isAdmin_WhenUserRolesAreNull_ShouldReturnFalse() {
        testUser.setRoles(null); // Явно устанавливаем null роли
        UserDto userDtoWithNullRoles = new UserDto();
        userDtoWithNullRoles.setId(1L);
        userDtoWithNullRoles.setRoles(null); // Роли null в DTO

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(testUser)).thenReturn(userDtoWithNullRoles);

        boolean result = userService.isAdmin(1L);

        assertFalse(result);
        verify(userRepository).findById(1L);
        verify(userMapper).toDto(testUser);
    }

    @Test
    void isAdmin_WhenUserRolesAreEmpty_ShouldReturnFalse() {
        testUser.setRoles(Arrays.asList()); // Пустой список ролей
        UserDto userDtoWithEmptyRoles = new UserDto();
        userDtoWithEmptyRoles.setId(1L);
        userDtoWithEmptyRoles.setRoles(Arrays.asList()); // Пустой список ролей в DTO

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(testUser)).thenReturn(userDtoWithEmptyRoles);

        boolean result = userService.isAdmin(1L);

        assertFalse(result);
        verify(userRepository).findById(1L);
        verify(userMapper).toDto(testUser);
    }

    @Test
    void delete_WhenUserExists_ShouldDeleteSuccessfully() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.delete(1L);

        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void delete_WhenUserNotExists_ShouldThrowException() {
        when(userRepository.existsById(1L)).thenReturn(false);

        OperationNotAllowedException exception = assertThrows(OperationNotAllowedException.class,
                () -> userService.delete(1L));

        assertTrue(exception.getMessage().contains("User cant be deleted"));
        verify(userRepository).existsById(1L);
        verify(userRepository, never()).deleteById(1L);
    }

    @Test
    void register_ShouldSetCorrectUserProperties() {
        when(userRepository.existsByUsernameOrEmail(anyString(), anyString())).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(userRole);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername(testUserDto.getUsername());
        savedUser.setPassword("encodedPassword");
        savedUser.setEmail(testUserDto.getEmail());
        savedUser.setFirstName(testUserDto.getFirstName());
        savedUser.setLastName(testUserDto.getLastName());
        savedUser.setStatus(Status.ACTIVE);
        savedUser.setRoles(Arrays.asList(userRole));

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userMapper.toDto(any(User.class))).thenReturn(testUserDto);

        userService.register(testUserDto, passwordEncoder);

        verify(userRepository).save(argThat(user -> {
            assertEquals(Status.ACTIVE, user.getStatus());
            assertTrue(user.getRoles().contains(userRole));
            assertEquals("encodedPassword", user.getPassword());
            assertEquals(testUserDto.getUsername(), user.getUsername());
            assertEquals(testUserDto.getEmail(), user.getEmail());
            return true;
        }));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_ShouldReturnPageOfUsers() {
        UserFilterModel filterModel = new UserFilterModel();
        filterModel.setUsername("testuser");
        filterModel.setFirstName("John");
        filterModel.setLastName("Doe");
        filterModel.setEmail("test@example.com");
        filterModel.setStatus(Status.ACTIVE);
        filterModel.setCards(Arrays.asList(1L, 2L, 3L));

        PageRequest pageRequest = PageRequest.of(0, 10);
        filterModel.setPage(new PageModel(0, 10));

        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageRequest, users.size());

        when(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(userPage);

        Page<User> result = userService.filter(filterModel);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(users, result.getContent());
        verify(userRepository).findAll(any(Specification.class), eq(pageRequest));
    }

    @Test
    void update_WhenUserExists_ShouldUpdateSuccessfully() {
        UserDto updatedUserDto = new UserDto();
        updatedUserDto.setUsername("updateduser");
        updatedUserDto.setFirstName("Jane");
        updatedUserDto.setLastName("Smith");
        updatedUserDto.setEmail("updated@example.com");
        updatedUserDto.setRoles(Arrays.asList("ROLE_USER", "ROLE_ADMIN"));

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setUsername("updateduser");
        updatedUser.setFirstName("Jane");
        updatedUser.setLastName("Smith");
        updatedUser.setEmail("updated@example.com");
        updatedUser.setStatus(Status.ACTIVE);
        updatedUser.setRoles(Arrays.asList(userRole, adminRole));

        UserDto expectedDto = new UserDto();
        expectedDto.setId(1L);
        expectedDto.setUsername("updateduser");
        expectedDto.setFirstName("Jane");
        expectedDto.setLastName("Smith");
        expectedDto.setEmail("updated@example.com");
        expectedDto.setRoles(Arrays.asList("ROLE_USER", "ROLE_ADMIN"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(roleRepository.findByName("ROLE_USER")).thenReturn(userRole);
        when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(adminRole);

        when(userRepository.save(testUser)).thenReturn(updatedUser);
        when(userMapper.toDto(updatedUser)).thenReturn(expectedDto);

        UserDto result = userService.update(1L, updatedUserDto);

        assertNotNull(result);
        assertEquals("updateduser", result.getUsername());
        assertEquals("Jane", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("updated@example.com", result.getEmail());

        verify(userRepository).findById(1L);
        verify(userRepository).save(testUser);
        verify(roleRepository).findByName("ROLE_USER");
        verify(roleRepository).findByName("ROLE_ADMIN");
        verify(userMapper).toDto(updatedUser);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_WithNullValues_ShouldHandleCorrectly() {
        UserFilterModel filterModel = new UserFilterModel();
        filterModel.setPage(new PageModel(0, 10));

        PageRequest pageRequest = PageRequest.of(0, 10);
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageRequest, users.size());

        when(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(userPage);

        Page<User> result = userService.filter(filterModel);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(userRepository).findAll(any(Specification.class), eq(pageRequest));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_WithEmptyCardList_ShouldHandleCorrectly() {
        UserFilterModel filterModel = new UserFilterModel();
        filterModel.setUsername("testuser");
        filterModel.setCards(Arrays.asList());
        filterModel.setPage(new PageModel(0, 10));

        PageRequest pageRequest = PageRequest.of(0, 10);
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, pageRequest, users.size());

        when(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(userPage);

        Page<User> result = userService.filter(filterModel);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(userRepository).findAll(any(Specification.class), eq(pageRequest));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_WithDifferentPageParameters_ShouldWorkCorrectly() {
        UserFilterModel filterModel = new UserFilterModel();
        filterModel.setUsername("testuser");
        filterModel.setPage(new PageModel(2, 5));

        PageRequest expectedPageRequest = PageRequest.of(2, 5);
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users, expectedPageRequest, 15);

        when(userRepository.findAll(any(Specification.class), eq(expectedPageRequest)))
                .thenReturn(userPage);

        Page<User> result = userService.filter(filterModel);

        assertNotNull(result);
        assertEquals(15, result.getTotalElements());
        assertEquals(2, result.getNumber());
        assertEquals(5, result.getSize());
        verify(userRepository).findAll(any(Specification.class), eq(expectedPageRequest));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_WithEmptyResult_ShouldReturnEmptyPage() {
        UserFilterModel filterModel = new UserFilterModel();
        filterModel.setUsername("nonexistent");
        filterModel.setPage(new PageModel(0, 10));

        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<User> emptyPage = new PageImpl<>(Arrays.asList(), pageRequest, 0);

        when(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(emptyPage);

        Page<User> result = userService.filter(filterModel);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(userRepository).findAll(any(Specification.class), eq(pageRequest));
    }
}