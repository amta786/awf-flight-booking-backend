package com.example.flights.web;

import com.example.flights.amadeus.AmadeusClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/flights")
public class FlightController {
    private final AmadeusClient amadeus;
    public FlightController(AmadeusClient amadeus) { this.amadeus = amadeus; }

    // GET /api/flights/search?origin=HYD&destination=DEL&date=2027-01-15&adults=1
    @GetMapping("/search")
    public JsonNode search(@RequestParam String origin, @RequestParam String destination,
                           @RequestParam String date, @RequestParam(defaultValue = "1") int adults,
                           @RequestParam(defaultValue = "10") int max,
                           @RequestParam(defaultValue = "INR") String currency) {
        return amadeus.searchFlights(origin.toUpperCase(), destination.toUpperCase(), date, adults, max, currency);
    }
}
