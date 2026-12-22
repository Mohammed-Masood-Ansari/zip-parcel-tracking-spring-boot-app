package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.ParcelStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateParcelStatusRequest(
        @NotNull ParcelStatus status,
        @Size(max = 500) String note
) {
}
