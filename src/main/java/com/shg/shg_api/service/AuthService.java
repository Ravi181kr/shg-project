
package com.shg.shg_api.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.shg.shg_api.dto.LoginRequest;
import com.shg.shg_api.dto.LoginResponse;
import com.shg.shg_api.entity.AppUser;
import com.shg.shg_api.repository.AppUserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(LoginRequest request) {

        AppUser user = userRepository
                .findByUsername(request.username().trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"));

        if (!user.isEnabled()
                || !passwordEncoder.matches(
                        request.password(),
                        user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password");
        }

        Instant now = Instant.now();
        Instant expiry = now.plus(8, ChronoUnit.HOURS);

        String userRole = user.getRole();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("shg-api")
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(user.getUsername())
                .claim("scope", "ROLE_" + userRole)
                .claim("roles", List.of(userRole))
                .build();

        String token = jwtEncoder
        .encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims))
        .getTokenValue();

        return new LoginResponse(
                token,
                "Bearer",
                28800,
                user.getUsername(),
                userRole
        );
    }
}
