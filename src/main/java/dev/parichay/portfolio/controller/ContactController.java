package dev.parichay.portfolio.controller;

import dev.parichay.portfolio.dto.ContactRequest;
import dev.parichay.portfolio.dto.ContactResponse;
import dev.parichay.portfolio.ratelimit.IpRateLimiter;
import dev.parichay.portfolio.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;
    private final IpRateLimiter rateLimiter;

    public ContactController(ContactService contactService, IpRateLimiter rateLimiter) {
        this.contactService = contactService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ResponseEntity<ContactResponse> submit(
            @Valid @RequestBody ContactRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = extractClientIp(servletRequest);
        if (!rateLimiter.tryConsume(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", String.valueOf(rateLimiter.getWindowSeconds()))
                    .body(new ContactResponse(
                            "rate_limited",
                            "Too many contact requests from this IP. Please try again later.",
                            java.time.Instant.now()
                    ));
        }

        ContactResponse response = contactService.processContact(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private static String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
