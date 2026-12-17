package com.flexfit.service.impl;

import com.flexfit.dto.AuthResponse;
import com.flexfit.dto.LoginRequest;
import com.flexfit.dto.RegisterRequest;
import com.flexfit.dto.UserResponse;
import com.flexfit.entity.MemberProfile;
import com.flexfit.entity.TrainerProfile;
import com.flexfit.entity.User;
import com.flexfit.enums.Role;
import com.flexfit.exception.DuplicateResourceException;
import com.flexfit.exception.ResourceNotFoundException;
import com.flexfit.mapper.UserMapper;
import com.flexfit.repository.MemberProfileRepository;
import com.flexfit.repository.TrainerProfileRepository;
import com.flexfit.repository.UserRepository;
import com.flexfit.security.CustomUserDetailsService;
import com.flexfit.security.JwtService;
import com.flexfit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final MemberProfileRepository memberProfileRepository;
    private final TrainerProfileRepository trainerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        Role assignedRole = request.getRole() != null ? request.getRole() : Role.MEMBER;

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(assignedRole)
                .phoneNumber(request.getPhoneNumber())
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        // Initialize role-specific profile automatically
        if (assignedRole == Role.MEMBER) {
            memberProfileRepository.save(MemberProfile.builder().user(savedUser).build());
        } else if (assignedRole == Role.TRAINER) {
            trainerProfileRepository.save(TrainerProfile.builder().user(savedUser).build());
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtService.generateToken(userDetails, savedUser.getRole().name(), savedUser.getId());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(userMapper.toResponse(savedUser))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails, user.getRole().name(), user.getId());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(userMapper.toResponse(user))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }
}
