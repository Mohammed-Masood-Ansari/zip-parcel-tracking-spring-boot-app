package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                           String email, AppRole role) { }
