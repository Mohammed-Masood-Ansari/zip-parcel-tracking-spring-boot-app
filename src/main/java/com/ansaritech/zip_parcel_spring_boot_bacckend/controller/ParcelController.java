package com.ansaritech.zip_parcel_spring_boot_bacckend.controller;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.CreateParcelRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.ParcelResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.service.ParcelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/parcels")
@PreAuthorize("hasRole('CUSTOMER')")
public class ParcelController {
    private final ParcelService parcelService;

    @PostMapping
    public ResponseEntity<ParcelResponse> create(@Valid @RequestBody CreateParcelRequest request,
                                                 Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(parcelService.create(authentication.getName(), request));
    }

    @GetMapping
    public List<ParcelResponse> findMine(Authentication authentication) {
        return parcelService.findAllForCustomer(authentication.getName());
    }

    @GetMapping("/{trackingNumber}")
    public ParcelResponse findMineByTrackingNumber(@PathVariable String trackingNumber,
                                                   Authentication authentication) {
        return parcelService.findForCustomer(authentication.getName(), trackingNumber);
    }
}
