package com.ansaritech.zip_parcel_spring_boot_bacckend.mapper;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.RegisterRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.AuthResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.AppUser;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.Role;
import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppUserMapper {

    @Mapping(target = "role", source = "roleEntity")
    AppUser toEntity(RegisterRequest request, String passwordHash, Role roleEntity);

    @Mapping(target = "accessToken", source = "accessToken")
    @Mapping(target = "tokenType", constant = "Bearer")
    @Mapping(target = "expiresInSeconds", source = "expiresInSeconds")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "role", expression = "java(AppRole.valueOf(user.getRole().getName()))")
    AuthResponse toAuthResponse(AppUser user, String accessToken, long expiresInSeconds);
}
