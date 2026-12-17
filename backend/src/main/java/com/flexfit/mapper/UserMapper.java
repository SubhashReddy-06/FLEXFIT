package com.flexfit.mapper;

import com.flexfit.dto.UserResponse;
import com.flexfit.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .phoneNumber(user.getPhoneNumber())
                .profileImage(user.getProfileImage())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
