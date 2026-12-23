package dev.parichay.portfolio.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.parichay.portfolio.dto.ContactResponse;
import dev.parichay.portfolio.ratelimit.IpRateLimiter;
import dev.parichay.portfolio.service.ContactService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContactService contactService;

    @MockitoBean
    private IpRateLimiter rateLimiter;

    @Test
    void returnsCreatedWhenPayloadValidAndWithinRateLimit() throws Exception {
        when(rateLimiter.tryConsume(anyString())).thenReturn(true);
        when(contactService.processContact(any(), anyString()))
                .thenReturn(ContactResponse.accepted("Message received and forwarded."));

        String body = """
                {
                  "name": "Recruiter",
                  "email": "recruiter@company.com",
                  "message": "Hello Parichay, we have a Java backend opening.",
                  "website": ""
                }
                """;

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("accepted"));

        verify(contactService).processContact(any(), anyString());
    }

    @Test
    void returnsBadRequestWhenValidationFails() throws Exception {
        String invalidBody = """
                {
                  "name": "A",
                  "email": "not-an-email",
                  "message": "short"
                }
                """;

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("validation_error"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.message").exists());

        verifyNoInteractions(contactService);
    }

    @Test
    void returnsTooManyRequestsWhenRateLimitExceeded() throws Exception {
        when(rateLimiter.tryConsume(anyString())).thenReturn(false);
        when(rateLimiter.getWindowSeconds()).thenReturn(900L);

        String body = """
                {
                  "name": "Tester",
                  "email": "tester@example.com",
                  "message": "Testing rate limiting on contact endpoint."
                }
                """;

        mockMvc.perform(post("/api/contact")
                        .header("X-Forwarded-For", "203.0.113.42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "900"))
                .andExpect(jsonPath("$.status").value("rate_limited"));

        verifyNoInteractions(contactService);
    }

    @Test
    void allowsConfiguredCorsOriginAndRejectsUnconfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/contact")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options("/api/contact")
                        .header("Origin", "https://evil-site.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
