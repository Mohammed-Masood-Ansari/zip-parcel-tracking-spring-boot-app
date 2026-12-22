package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateStaffUserRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 15) String password,
        @NotNull AppRole role
) { }
