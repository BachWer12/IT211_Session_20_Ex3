package com.session20ex03.service;

import com.session20ex03.dto.AuthResponse;
import com.session20ex03.dto.LoginRequest;
import com.session20ex03.dto.RefreshTokenRequest;
import com.session20ex03.entity.AppUser;
import com.session20ex03.entity.UserToken;
import com.session20ex03.repository.AppUserRepository;
import com.session20ex03.repository.UserTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        saveRefreshToken(user, refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        UserToken userToken = userTokenRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (userToken.isRevoked() || userToken.isExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        AppUser user = userToken.getUser();

        if (!jwtService.isTokenValid(request.getRefreshToken(), user)) {
            userToken.setExpired(true);
            userToken.setRevoked(true);
            userTokenRepository.save(userToken);
            throw new RuntimeException("Refresh token is invalid");
        }

        String newAccessToken = jwtService.generateAccessToken(user);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .build();
    }

    public void logout() {
        AppUser currentUser = (AppUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        var activeTokens = userTokenRepository
                .findAllByUserAndExpiredFalseAndRevokedFalse(currentUser);

        var revokedTokens = activeTokens.stream()
                .peek(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                })
                .collect(Collectors.toList());

        userTokenRepository.saveAll(revokedTokens);

        SecurityContextHolder.clearContext();
    }

    private void saveRefreshToken(AppUser user, String refreshToken) {
        UserToken userToken = UserToken.builder()
                .user(user)
                .refreshToken(refreshToken)
                .revoked(false)
                .expired(false)
                .build();

        userTokenRepository.save(userToken);
    }
}