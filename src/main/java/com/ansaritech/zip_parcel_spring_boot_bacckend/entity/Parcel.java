package com.ansaritech.zip_parcel_spring_boot_bacckend.entity;

import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.ParcelStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "parcels", uniqueConstraints = @UniqueConstraint(name = "uk_parcels_tracking_number", columnNames = "tracking_number"))
public class Parcel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, length = 40,unique = true)
    private String trackingNumber;

    @Column(name = "customer_subject", nullable = false, length = 255)
    private String customerSubject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_agent_id")
    private AppUser deliveryAgent;

    @Column(name = "sender_name", nullable = false, length = 120)
    private String senderName;

    @Column(name = "sender_phone", nullable = false, length = 30)
    private String senderPhone;

    @Column(name = "recipient_name", nullable = false, length = 120)
    private String recipientName;

    @Column(name = "recipient_phone", nullable = false, length = 30)
    private String recipientPhone;

    @Column(name = "pickup_address", nullable = false, length = 500)
    private String pickupAddress;

    @Column(name = "delivery_address", nullable = false, length = 500)
    private String deliveryAddress;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "weight_kg", nullable = false, precision = 8, scale = 3)
    private BigDecimal weightKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ParcelStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "parcel", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC, id ASC")
    private List<TrackingEvent> trackingEvents = new ArrayList<>();

    public Parcel(String customerSubject, String senderName, String senderPhone,
                  String recipientName, String recipientPhone, String pickupAddress,
                  String deliveryAddress, String description, BigDecimal weightKg) {
        this.trackingNumber = "PAR-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
        this.customerSubject = customerSubject;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.description = description;
        this.weightKg = weightKg;
        this.status = ParcelStatus.BOOKED;
        this.createdAt = Instant.now();
    }

    public void addTrackingEvent(ParcelStatus eventStatus, String note) {
        trackingEvents.add(new TrackingEvent(this, eventStatus, note, Instant.now()));
    }

    public void setStatus(ParcelStatus status) {
        this.status = status;
    }

    public void assignTo(AppUser deliveryAgent) {
        this.deliveryAgent = deliveryAgent;
    }

}
