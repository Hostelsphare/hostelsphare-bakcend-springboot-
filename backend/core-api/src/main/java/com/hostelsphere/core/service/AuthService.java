package com.hostelsphere.core.service;

import com.hostelsphere.core.dto.AuthRequest;
import com.hostelsphere.core.dto.AuthResponse;
import com.hostelsphere.core.dto.RegisterRequest;
import com.hostelsphere.core.entity.Role;
import com.hostelsphere.core.entity.User;
import com.hostelsphere.core.repository.RoleRepository;
import com.hostelsphere.core.repository.UserRepository;
import com.hostelsphere.core.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${jwt.access-ttl:3600}")
    private long accessTtlSeconds;

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmailAndIsActiveTrue(request.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        List<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        String accessToken = jwtService.createAccessToken(user.getId(), user.getEmail(), roles);
        String refreshToken = jwtService.createRefreshToken(user.getId());
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .expiresInSeconds(accessTtlSeconds)
            .userId(user.getId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .roles(roles)
            .build();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Role studentRole = roleRepository.findByName("STUDENT")
            .orElseThrow(() -> new IllegalStateException("STUDENT role not found"));
        User user = User.builder()
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .fullName(request.getFullName())
            .phone(request.getPhone())
            .isActive(true)
            .roles(Set.of(studentRole))
            .build();
        user = userRepository.save(user);
        List<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        String accessToken = jwtService.createAccessToken(user.getId(), user.getEmail(), roles);
        String refreshToken = jwtService.createRefreshToken(user.getId());
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .expiresInSeconds(accessTtlSeconds)
            .userId(user.getId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .roles(roles)
            .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(String refreshToken) {
        var userId = jwtService.parseRefreshToken(refreshToken);
        if (userId == null) throw new IllegalArgumentException("Invalid refresh token");
        User user = userRepository.findByIdWithRoles(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        String accessToken = jwtService.createAccessToken(user.getId(), user.getEmail(), roles);
        String newRefresh = jwtService.createRefreshToken(user.getId());
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(newRefresh)
            .expiresInSeconds(accessTtlSeconds)
            .userId(user.getId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .roles(roles)
            .build();
    }
}
