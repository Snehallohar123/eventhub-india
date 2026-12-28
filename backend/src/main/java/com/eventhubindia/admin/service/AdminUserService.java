package com.eventhubindia.admin.service;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.user.entity.Role;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<AdminDtos.UserSummaryDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional
    public void suspend(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setStatus(User.UserStatus.SUSPENDED);
        userRepository.save(user);
    }

    @Transactional
    public void reactivate(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setStatus(User.UserStatus.ACTIVE);
        userRepository.save(user);
    }

    private AdminDtos.UserSummaryDto toDto(User user) {
        return AdminDtos.UserSummaryDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus().name())
                .roles(user.getRoles().stream().map(Role::getName).toList())
                .build();
    }
}
