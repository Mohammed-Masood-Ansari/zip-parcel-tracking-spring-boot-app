package com.ansaritech.zip_parcel_spring_boot_bacckend.mapper;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.CurrentUserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthenticationMapper {

    @Mapping(target = "role", source = "roleName")
    CurrentUserResponse toCurrentUserResponse(String email, String roleName);
}
