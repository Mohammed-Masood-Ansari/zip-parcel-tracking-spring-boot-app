package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.ParcelStatus;

import java.time.Instant;

public record TrackingEventResponse(ParcelStatus status, String note, Instant createdAt) {

}
