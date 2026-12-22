package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateParcelRequest(
        @NotBlank @Size(max = 120) String senderName,
        @NotBlank @Size(max = 30) String senderPhone,
        @NotBlank @Size(max = 120) String recipientName,
        @NotBlank @Size(max = 30) String recipientPhone,
        @NotBlank @Size(max = 500) String pickupAddress,
        @NotBlank @Size(max = 500) String deliveryAddress,
        @NotBlank @Size(max = 500) String description,
        @NotNull @DecimalMin(value = "0.001") BigDecimal weightKg
) {
}
