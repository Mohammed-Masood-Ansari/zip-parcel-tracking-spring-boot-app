package com.ansaritech.zip_parcel_spring_boot_bacckend.controller;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.UpdateParcelStatusRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.ParcelResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.service.ParcelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/delivery/parcels")
@PreAuthorize("hasRole('DELIVERY_AGENT')")
public class DeliveryAgentParcelController {
    private final ParcelService parcelService;

    @GetMapping
    public List<ParcelResponse> findAssigned(Authentication authentication) {
        return parcelService.findAssignedToDeliveryAgent(authentication.getName());
    }

    @PatchMapping("status/{trackingNumber}")
    public ParcelResponse updateStatus(@PathVariable String trackingNumber,
                                       @Valid @RequestBody UpdateParcelStatusRequest request,
                                       Authentication authentication) {
        return parcelService.updateStatus(authentication.getName(), trackingNumber, request);
    }
}
