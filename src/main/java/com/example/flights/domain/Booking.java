package com.example.flights.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity @Table(name = "bookings") @Getter @Setter
public class Booking {
    public enum Status { PENDING, CONFIRMED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "user_id") private AppUser user;
    @Column(length = 3, nullable = false) private String origin;
    @Column(length = 3, nullable = false) private String destination;
    @Column(name = "departure_date", nullable = false) private LocalDate departureDate;
    private String airline;
    @Column(name = "total_price", nullable = false) private BigDecimal totalPrice;
    @Column(length = 3, nullable = false) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.PENDING;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "offer_json", columnDefinition = "jsonb", nullable = false)
    private String offerJson;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();
}
