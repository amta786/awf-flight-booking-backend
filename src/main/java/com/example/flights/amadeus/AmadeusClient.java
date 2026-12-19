package com.example.flights.amadeus;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;

@Component
public class AmadeusClient {
    private final RestClient rest;
    private final String clientId, clientSecret;
    private String token;
    private Instant expiresAt = Instant.EPOCH;

    public AmadeusClient(@Value("${amadeus.base-url}") String baseUrl,
                         @Value("${amadeus.client-id}") String clientId,
                         @Value("${amadeus.client-secret}") String clientSecret) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private synchronized String token() {
        if (token == null || Instant.now().isAfter(expiresAt.minusSeconds(30))) {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            JsonNode res = rest.post().uri("/v1/security/oauth2/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(JsonNode.class);
            token = res.get("access_token").asText();
            expiresAt = Instant.now().plusSeconds(res.get("expires_in").asLong());
        }
        return token;
    }

    /** Flight Offers Search: returns Amadeus JSON as-is (data[], dictionaries). */
    public JsonNode searchFlights(String origin, String destination, String date,
                                  int adults, int max, String currency) {
        return rest.get().uri(u -> u.path("/v2/shopping/flight-offers")
                        .queryParam("originLocationCode", origin)
                        .queryParam("destinationLocationCode", destination)
                        .queryParam("departureDate", date)
                        .queryParam("adults", adults)
                        .queryParam("max", max)
                        .queryParam("currencyCode", currency)
                        .build())
                .header("Authorization", "Bearer " + token())
                .retrieve().body(JsonNode.class);
    }
}
