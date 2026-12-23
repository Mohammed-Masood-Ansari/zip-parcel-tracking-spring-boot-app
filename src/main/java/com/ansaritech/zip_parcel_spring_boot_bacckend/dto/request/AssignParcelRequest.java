package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignParcelRequest(
        @NotBlank @Email @Size(max = 254) String deliveryAgentEmail
) {
}
