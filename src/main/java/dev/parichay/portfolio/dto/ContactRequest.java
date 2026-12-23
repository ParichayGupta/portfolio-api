package dev.parichay.portfolio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Name is required.")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters.")
        String name,

        @NotBlank(message = "Email is required.")
        @Email(message = "Please provide a valid email address.")
        @Size(max = 160, message = "Email must not exceed 160 characters.")
        String email,

        @NotBlank(message = "Message is required.")
        @Size(min = 10, max = 4000, message = "Message must be between 10 and 4000 characters.")
        String message,

        @Size(max = 200)
        String website
) {}
