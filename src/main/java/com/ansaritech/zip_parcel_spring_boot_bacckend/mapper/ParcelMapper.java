package com.ansaritech.zip_parcel_spring_boot_bacckend.mapper;

import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.request.CreateParcelRequest;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.ParcelResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.dto.response.TrackingEventResponse;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.Parcel;
import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.TrackingEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParcelMapper {

    @Mapping(target = "deliveryAgentEmail", source = "deliveryAgent.email")
    ParcelResponse toResponse(Parcel parcel);

    TrackingEventResponse toResponse(TrackingEvent trackingEvent);

    @Mapping(target = "customerSubject", source = "customerSubject")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "trackingEvents", ignore = true)
    Parcel toEntity(CreateParcelRequest request, String customerSubject);
}
