package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;

public record CurrentUserResponse(String email, AppRole role) { }
