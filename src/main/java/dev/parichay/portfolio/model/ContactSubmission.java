package dev.parichay.portfolio.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "contact_submissions")
public class ContactSubmission {

    @Id
    private String id;
    private String name;
    private String email;
    private String message;
    private String clientIp;
    private Instant createdAt;
    private boolean emailDelivered;

    public ContactSubmission() {}

    public ContactSubmission(
            String name,
            String email,
            String message,
            String clientIp,
            Instant createdAt,
            boolean emailDelivered
    ) {
        this.name = name;
        this.email = email;
        this.message = message;
        this.clientIp = clientIp;
        this.createdAt = createdAt;
        this.emailDelivered = emailDelivered;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }

    public String getClientIp() {
        return clientIp;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isEmailDelivered() {
        return emailDelivered;
    }

    public void setEmailDelivered(boolean emailDelivered) {
        this.emailDelivered = emailDelivered;
    }
}
