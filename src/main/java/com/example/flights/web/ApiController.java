package com.example.flights.web;

import com.example.flights.domain.*;
import com.example.flights.service.BookingService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final BookingService svc;
    public ApiController(BookingService svc) { this.svc = svc; }

    record UserReq(@Email @NotBlank String email, @NotBlank String fullName, String phone) {}
    record BookingReq(@NotNull UUID userId, @NotNull JsonNode flightOffer) {}
    record PayReq(boolean success, String providerRef) {}
    record CancelReq(String reason) {}
    record ResolveReq(boolean approved) {}

    @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED)
    public AppUser createUser(@Valid @RequestBody UserReq r) { return svc.createUser(r.email(), r.fullName(), r.phone()); }

    @GetMapping("/users/lookup")
    public AppUser lookup(@RequestParam String email) { return svc.findUserByEmail(email); }

    @PostMapping("/bookings") @ResponseStatus(HttpStatus.CREATED)
    public Booking book(@Valid @RequestBody BookingReq r) { return svc.createBooking(r.userId(), r.flightOffer()); }

    @GetMapping("/users/{userId}/bookings")
    public List<Booking> userBookings(@PathVariable UUID userId) { return svc.userBookings(userId); }

    @GetMapping("/bookings/{id}")
    public Booking booking(@PathVariable UUID id) { return svc.getBooking(id); }

    @PostMapping("/bookings/{id}/pay")
    public Payment pay(@PathVariable UUID id, @RequestBody PayReq r) { return svc.pay(id, r.success(), r.providerRef()); }

    @GetMapping("/bookings/{id}/payments")
    public List<Payment> payments(@PathVariable UUID id) { return svc.bookingPayments(id); }

    @PostMapping("/bookings/{id}/cancel")
    public Refund cancel(@PathVariable UUID id, @RequestBody(required = false) CancelReq r) {
        return svc.cancelAndRequestRefund(id, r == null ? null : r.reason());
    }

    @GetMapping("/bookings/{id}/refunds")
    public List<Refund> refunds(@PathVariable UUID id) { return svc.bookingRefunds(id); }

    @PostMapping("/refunds/{id}/resolve")
    public Refund resolve(@PathVariable UUID id, @RequestBody ResolveReq r) { return svc.resolveRefund(id, r.approved()); }
}
