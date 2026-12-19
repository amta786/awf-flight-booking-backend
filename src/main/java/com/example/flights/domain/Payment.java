package com.example.flights.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "payments") @Getter @Setter
public class Payment {
    public enum Status { INITIATED, SUCCESS, FAILED, REFUNDED }

    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "booking_id") private Booking booking;
    @Column(nullable = false) private BigDecimal amount;
    @Column(length = 3, nullable = false) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.INITIATED;
    @Column(name = "provider_ref") private String providerRef;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();
}
