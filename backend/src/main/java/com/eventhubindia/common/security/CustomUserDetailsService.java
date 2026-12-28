package com.eventhubindia.common.security;

import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String emailOrId) {
        User user = userRepository.findByEmail(emailOrId)
                .or(() -> tryLoadById(emailOrId))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + emailOrId));

        List<GrantedAuthority> authorities = user.getRoles().stream()
        .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
        .toList();

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getId().toString())
                .password(user.getPasswordHash() == null ? "" : user.getPasswordHash())
                .authorities(authorities)
                .disabled(user.getStatus() != User.UserStatus.ACTIVE)
                .build();
    }

    private java.util.Optional<User> tryLoadById(String maybeId) {
        try {
            return userRepository.findById(UUID.fromString(maybeId));
        } catch (IllegalArgumentException e) {
            return java.util.Optional.empty();
        }
    }
}
