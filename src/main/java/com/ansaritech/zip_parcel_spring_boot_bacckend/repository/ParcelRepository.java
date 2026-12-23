package com.ansaritech.zip_parcel_spring_boot_bacckend.repository;

import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {

    Optional<Parcel> findByTrackingNumber(String trackingNumber);

    Optional<Parcel> findByTrackingNumberAndCustomerSubject(String trackingNumber, String customerSubject);

    Optional<Parcel> findByTrackingNumberAndDeliveryAgent_Email(String trackingNumber, String deliveryAgentEmail);

    List<Parcel> findAllByCustomerSubjectOrderByCreatedAtDesc(String customerSubject);

    List<Parcel> findAllByDeliveryAgent_EmailOrderByCreatedAtDesc(String deliveryAgentEmail);
}
