package com.ansaritech.zip_parcel_spring_boot_bacckend.controller;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.LoginRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.CreateStaffUserRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.RegisterRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.AuthResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.CurrentUserResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.AppUser;
import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;
import com.ansaritech.zip_parcel_spring_boot_bacckend.mapper.AuthenticationMapper;
import com.ansaritech.zip_parcel_spring_boot_bacckend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AuthenticationMapper authenticationMapper;

    @PostMapping("/register")
    public ResponseEntity<CurrentUserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/staff-users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CurrentUserResponse> createStaffUser(@Valid @RequestBody CreateStaffUserRequest request) {
        AppUser user = authService.createStaffUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CurrentUserResponse(user.getEmail(), AppRole.valueOf(user.getRole().getName())));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/admin/login")
    public AuthResponse adminLogin(@Valid @RequestBody LoginRequest request) {
        return authService.adminLogin(request);
    }

    @GetMapping("/me")
    public CurrentUserResponse currentUser(Authentication authentication) {
        String roleName = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("The authenticated account has no application role"));
        return authenticationMapper.toCurrentUserResponse(authentication.getName(), roleName);
    }
}
