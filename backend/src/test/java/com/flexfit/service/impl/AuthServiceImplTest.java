package com.flexfit.service.impl;

import com.flexfit.dto.AuthResponse;
import com.flexfit.dto.LoginRequest;
import com.flexfit.dto.RegisterRequest;
import com.flexfit.dto.UserResponse;
import com.flexfit.entity.User;
import com.flexfit.enums.Role;
import com.flexfit.exception.DuplicateResourceException;
import com.flexfit.mapper.UserMapper;
import com.flexfit.repository.MemberProfileRepository;
import com.flexfit.repository.TrainerProfileRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.security.CustomUserDetailsService;
import com.flexfit.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private MemberProfileRepository memberProfileRepository;
    @Mock private TrainerProfileRepository trainerProfileRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_newMember_returnsTokenAndUser() {
        RegisterRequest req = RegisterRequest.builder()
                .fullName("Test User")
                .email("test@flexfit.com")
                .password("Password123")
                .role(Role.MEMBER)
                .build();

        User savedUser = User.builder().id(1L).fullName("Test User").email("test@flexfit.com").role(Role.MEMBER).build();
        UserDetails mockDetails = mock(UserDetails.class);

        when(userRepository.existsByEmail("test@flexfit.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userDetailsService.loadUserByUsername("test@flexfit.com")).thenReturn(mockDetails);
        when(jwtService.generateToken(mockDetails, "MEMBER", 1L)).thenReturn("jwt-token");
        when(userMapper.toResponse(savedUser)).thenReturn(UserResponse.builder().id(1L).email("test@flexfit.com").role(Role.MEMBER).build());

        AuthResponse response = authService.register(req);
        assertEquals("jwt-token", response.getToken());
        assertEquals("test@flexfit.com", response.getUser().getEmail());
        verify(memberProfileRepository, times(1)).save(any());
    }

    @Test
    void register_duplicateEmail_throwsDuplicateResourceException() {
        RegisterRequest req = RegisterRequest.builder()
                .fullName("Test User")
                .email("dup@flexfit.com")
                .password("Password123")
                .build();
        when(userRepository.existsByEmail("dup@flexfit.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(req));
    }

    @Test
    void login_validCredentials_returnsToken() {
        LoginRequest req = new LoginRequest("member@flexfit.com", "FlexFit@2026");
        User user = User.builder().id(2L).email("member@flexfit.com").role(Role.MEMBER).build();
        UserDetails mockDetails = mock(UserDetails.class);

        when(userRepository.findByEmail("member@flexfit.com")).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername("member@flexfit.com")).thenReturn(mockDetails);
        when(jwtService.generateToken(mockDetails, "MEMBER", 2L)).thenReturn("login-jwt");
        when(userMapper.toResponse(user)).thenReturn(UserResponse.builder().id(2L).email("member@flexfit.com").build());

        AuthResponse response = authService.login(req);
        assertEquals("login-jwt", response.getToken());
    }
}
