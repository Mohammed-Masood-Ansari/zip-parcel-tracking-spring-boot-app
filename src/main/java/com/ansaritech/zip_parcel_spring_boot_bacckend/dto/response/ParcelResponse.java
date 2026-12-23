package com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.ParcelStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ParcelResponse(
        String trackingNumber,
        String senderName,
        String senderPhone,
        String recipientName,
        String recipientPhone,
        String pickupAddress,
        String deliveryAddress,
        String description,
        BigDecimal weightKg,
        ParcelStatus status,
        String deliveryAgentEmail,
        Instant createdAt,
        List<TrackingEventResponse> trackingEvents
) {
}
