package dev.parichay.portfolio.dto;

import java.time.Instant;

public record ContactResponse(
        String status,
        String message,
        Instant timestamp
) {
    public static ContactResponse accepted(String message) {
        return new ContactResponse("accepted", message, Instant.now());
    }
}
