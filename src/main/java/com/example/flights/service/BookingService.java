package com.example.flights.service;

import com.example.flights.domain.*;
import com.example.flights.repo.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {
    private final AppUserRepository users;
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final RefundRepository refunds;

    public BookingService(AppUserRepository u, BookingRepository b, PaymentRepository p, RefundRepository r) {
        this.users = u; this.bookings = b; this.payments = p; this.refunds = r;
    }

    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }
    private static ResponseStatusException bad(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    @Transactional
    public AppUser createUser(String email, String fullName, String phone) {
        users.findByEmail(email).ifPresent(x -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered"); });
        AppUser u = new AppUser();
        u.setEmail(email); u.setFullName(fullName); u.setPhone(phone);
        return users.save(u);
    }

    /** Store a booking from one Amadeus flight offer (a single object from data[]). */
    @Transactional
    public Booking createBooking(UUID userId, JsonNode offer) {
        AppUser user = users.findById(userId).orElseThrow(() -> notFound("User"));
        try {
            JsonNode segs = offer.at("/itineraries/0/segments");
            JsonNode first = segs.get(0);
            JsonNode last = segs.get(segs.size() - 1);
            Booking b = new Booking();
            b.setUser(user);
            b.setOrigin(first.at("/departure/iataCode").asText());
            b.setDestination(last.at("/arrival/iataCode").asText());
            b.setDepartureDate(LocalDate.parse(first.at("/departure/at").asText().substring(0, 10)));
            b.setAirline(first.path("carrierCode").asText(null));
            b.setTotalPrice(new BigDecimal(offer.at("/price/grandTotal").asText()));
            b.setCurrency(offer.at("/price/currency").asText());
            b.setOfferJson(offer.toString());
            return bookings.save(b);
        } catch (RuntimeException e) {
            throw bad("Invalid flight offer payload: " + e.getMessage());
        }
    }

    public AppUser findUserByEmail(String email) {
        return users.findByEmail(email).orElseThrow(() -> notFound("User"));
    }

    public List<Booking> userBookings(UUID userId) { return bookings.findByUserIdOrderByCreatedAtDesc(userId); }

    public Booking getBooking(UUID id) { return bookings.findById(id).orElseThrow(() -> notFound("Booking")); }

    /**
     * Records a payment result. Plug your real gateway (Razorpay, Stripe...) in here;
     * success/providerRef should come from the gateway callback.
     */
    @Transactional
    public Payment pay(UUID bookingId, boolean gatewaySuccess, String providerRef) {
        Booking b = getBooking(bookingId);
        if (b.getStatus() != Booking.Status.PENDING) throw bad("Booking is " + b.getStatus());
        Payment p = new Payment();
        p.setBooking(b); p.setAmount(b.getTotalPrice()); p.setCurrency(b.getCurrency());
        p.setProviderRef(providerRef);
        p.setStatus(gatewaySuccess ? Payment.Status.SUCCESS : Payment.Status.FAILED);
        if (gatewaySuccess) b.setStatus(Booking.Status.CONFIRMED);
        return payments.save(p);
    }

    /** Cancels a booking; if it was paid, opens a refund request (returns null if nothing to refund). */
    @Transactional
    public Refund cancelAndRequestRefund(UUID bookingId, String reason) {
        Booking b = getBooking(bookingId);
        if (b.getStatus() == Booking.Status.CANCELLED) throw bad("Already cancelled");
        Payment paid = payments.findByBookingId(bookingId).stream()
                .filter(p -> p.getStatus() == Payment.Status.SUCCESS).findFirst().orElse(null);
        b.setStatus(Booking.Status.CANCELLED);
        if (paid == null) return null;
        Refund r = new Refund();
        r.setPayment(paid); r.setAmount(paid.getAmount()); r.setReason(reason);
        return refunds.save(r);
    }

    /** Admin / gateway callback: mark refund processed or rejected. */
    @Transactional
    public Refund resolveRefund(UUID refundId, boolean approved) {
        Refund r = refunds.findById(refundId).orElseThrow(() -> notFound("Refund"));
        if (r.getStatus() != Refund.Status.REQUESTED) throw bad("Refund already " + r.getStatus());
        r.setStatus(approved ? Refund.Status.PROCESSED : Refund.Status.REJECTED);
        r.setProcessedAt(Instant.now());
        if (approved) r.getPayment().setStatus(Payment.Status.REFUNDED);
        return r;
    }

    public List<Payment> bookingPayments(UUID bookingId) { return payments.findByBookingId(bookingId); }
    public List<Refund> bookingRefunds(UUID bookingId) { return refunds.findByPaymentBookingId(bookingId); }
}
