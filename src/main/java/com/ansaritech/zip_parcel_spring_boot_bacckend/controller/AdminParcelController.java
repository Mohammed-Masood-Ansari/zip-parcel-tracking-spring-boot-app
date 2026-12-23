package com.ansaritech.zip_parcel_spring_boot_bacckend.controller;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.AssignParcelRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.ParcelResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.service.ParcelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/parcels")
@PreAuthorize("hasRole('ADMIN')")
public class AdminParcelController {
    private final ParcelService parcelService;

    @PutMapping("assignment/{trackingNumber}")
    public ParcelResponse assign(@PathVariable String trackingNumber,
                                 @Valid @RequestBody AssignParcelRequest request) {
        return parcelService.assignToDeliveryAgent(trackingNumber, request);
    }
}
