package com.ansaritech.zip_parcel_spring_boot_bacckend.service;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.LoginRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.RegisterRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.CreateStaffUserRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.AuthResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.CurrentUserResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.AppUser;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.Role;
import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;
import com.ansaritech.zip_parcel_spring_boot_bacckend.mapper.AppUserMapper;
import com.ansaritech.zip_parcel_spring_boot_bacckend.repository.AppUserRepository;
import com.ansaritech.zip_parcel_spring_boot_bacckend.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final AppUserMapper userMapper;
    @Value("${security.jwt.issuer}")
    private final String issuer;
    @Value("${security.jwt.access-token-minutes:15}")
    private final long tokenLifetimeMinutes;

    public CurrentUserResponse register(RegisterRequest request) {
        AppUser user = createUser(request, AppRole.CUSTOMER);
        return new CurrentUserResponse(user.getEmail(), AppRole.valueOf(user.getRole().getName()));
    }

    public AppUser createStaffUser(CreateStaffUserRequest request) {
        if (request.role() == AppRole.CUSTOMER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Staff role must be ADMIN or DELIVERY_AGENT");
        }
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        Role role = roleRepository.findById(request.role().name())
                .orElseThrow(() -> new IllegalStateException("Role was not initialized: " + request.role()));
        RegisterRequest userRequest = new RegisterRequest(email, request.password());
        return userRepository.save(userMapper.toEntity(userRequest,
                passwordEncoder.encode(request.password()), role));
    }

    private AppUser createUser(RegisterRequest request, AppRole appRole) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        Role role = roleRepository.findById(appRole.name())
                .orElseThrow(() -> new IllegalStateException("Role was not initialized: " + appRole));

        return userRepository.save(userMapper.toEntity(request, passwordEncoder.encode(request.password()), role));
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = authenticate(request);
        return createAuthResponse(user);
    }

    public AuthResponse adminLogin(LoginRequest request) {
        AppUser user = authenticate(request);
        if (!AppRole.ADMIN.name().equals(user.getRole().getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return createAuthResponse(user);
    }

    private AppUser authenticate(LoginRequest request) {
        String email = normalizeEmail(request.email());
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return user;
    }

    private AuthResponse createAuthResponse(AppUser user) {
        Instant now = Instant.now();
        Duration tokenLifetime = Duration.ofMinutes(tokenLifetimeMinutes);
        Instant expiresAt = now.plus(tokenLifetime);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("roles", List.of("ROLE_" + user.getRole().getName()))
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();

        return userMapper.toAuthResponse(user, token, tokenLifetime.toSeconds());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
