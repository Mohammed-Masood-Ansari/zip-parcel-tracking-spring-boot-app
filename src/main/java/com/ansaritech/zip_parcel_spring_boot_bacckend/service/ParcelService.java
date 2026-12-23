package com.ansaritech.zip_parcel_spring_boot_bacckend.service;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.CreateParcelRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.AssignParcelRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.UpdateParcelStatusRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.ParcelResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.AppUser;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.Parcel;
import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.ParcelStatus;
import com.ansaritech.zip_parcel_spring_boot_bacckend.mapper.ParcelMapper;
import com.ansaritech.zip_parcel_spring_boot_bacckend.repository.AppUserRepository;
import com.ansaritech.zip_parcel_spring_boot_bacckend.repository.ParcelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ParcelService {
    private final ParcelRepository parcelRepository;
    private final AppUserRepository userRepository;
    private final ParcelMapper parcelMapper;

    @Transactional
    public ParcelResponse create(String customerEmail, CreateParcelRequest request) {
        Parcel parcel = parcelMapper.toEntity(request, customerEmail);
        parcel.addTrackingEvent(ParcelStatus.BOOKED, "Parcel booking created");
        return parcelMapper.toResponse(parcelRepository.save(parcel));
    }

    @Transactional(readOnly = true)
    public List<ParcelResponse> findAllForCustomer(String customerEmail) {
        return parcelRepository.findAllByCustomerSubjectOrderByCreatedAtDesc(customerEmail).stream()
                .map(parcelMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParcelResponse findForCustomer(String customerEmail, String trackingNumber) {
        Parcel parcel = parcelRepository.findByTrackingNumberAndCustomerSubject(trackingNumber, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcel not found"));
        return parcelMapper.toResponse(parcel);
    }

    @Transactional
    public ParcelResponse assignToDeliveryAgent(String trackingNumber, AssignParcelRequest request) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcel not found"));
        if (parcel.getStatus() != ParcelStatus.BOOKED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only booked parcels can be assigned");
        }
        AppUser deliveryAgent = userRepository.findByEmail(request.deliveryAgentEmail().trim().toLowerCase(Locale.ROOT))
                .filter(user -> "DELIVERY_AGENT".equals(user.getRole().getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Delivery agent account not found"));
        if (parcel.getDeliveryAgent() == null
                || !parcel.getDeliveryAgent().getEmail().equalsIgnoreCase(deliveryAgent.getEmail())) {
            parcel.assignTo(deliveryAgent);
            parcel.addTrackingEvent(ParcelStatus.BOOKED, "Assigned to delivery agent " + deliveryAgent.getEmail());
        }
        return parcelMapper.toResponse(parcelRepository.save(parcel));
    }

    @Transactional(readOnly = true)
    public List<ParcelResponse> findAssignedToDeliveryAgent(String deliveryAgentEmail) {
        return parcelRepository.findAllByDeliveryAgent_EmailOrderByCreatedAtDesc(deliveryAgentEmail).stream()
                .map(parcelMapper::toResponse)
                .toList();
    }

    @Transactional
    public ParcelResponse updateStatus(String deliveryAgentEmail, String trackingNumber,
                                       UpdateParcelStatusRequest request) {
        Parcel parcel = parcelRepository.findByTrackingNumberAndDeliveryAgent_Email(trackingNumber, deliveryAgentEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assigned parcel not found"));
        ParcelStatus currentStatus = parcel.getStatus();
        ParcelStatus nextStatus = request.status();
        if (!isAllowedTransition(currentStatus, nextStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Status cannot change from " + currentStatus + " to " + nextStatus);
        }
        parcel.setStatus(nextStatus);
        parcel.addTrackingEvent(nextStatus, request.note());
        return parcelMapper.toResponse(parcelRepository.save(parcel));
    }

    private boolean isAllowedTransition(ParcelStatus currentStatus, ParcelStatus nextStatus) {
        return switch (currentStatus) {
            case BOOKED -> nextStatus == ParcelStatus.PICKED_UP;
            case PICKED_UP -> nextStatus == ParcelStatus.IN_TRANSIT;
            case IN_TRANSIT -> nextStatus == ParcelStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> nextStatus == ParcelStatus.DELIVERED
                    || nextStatus == ParcelStatus.DELIVERY_FAILED;
            case DELIVERY_FAILED -> nextStatus == ParcelStatus.OUT_FOR_DELIVERY;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
