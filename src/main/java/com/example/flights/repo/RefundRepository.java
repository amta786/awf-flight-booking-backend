package com.example.flights.repo;

import com.example.flights.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface RefundRepository extends JpaRepository<Refund, UUID> {
    List<Refund> findByPaymentBookingId(UUID bookingId);
}
