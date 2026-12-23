package dev.parichay.portfolio.service;

import dev.parichay.portfolio.dto.ContactRequest;
import dev.parichay.portfolio.dto.ContactResponse;
import dev.parichay.portfolio.mail.EmailSender;
import dev.parichay.portfolio.model.ContactSubmission;
import dev.parichay.portfolio.repository.ContactSubmissionRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    private final ContactSubmissionRepository repository;
    private final EmailSender emailSender;

    public ContactService(ContactSubmissionRepository repository, EmailSender emailSender) {
        this.repository = repository;
        this.emailSender = emailSender;
    }

    public ContactResponse processContact(ContactRequest request, String clientIp) {
        if (request.website() != null && !request.website().isBlank()) {
            log.info("Honeypot triggered from IP {}; silently ignoring submission.", clientIp);
            return ContactResponse.accepted("Thank you for your message.");
        }

        String cleanName = request.name().trim();
        String cleanEmail = request.email().trim();
        String cleanMessage = request.message().trim();

        ContactSubmission submission = new ContactSubmission(
                cleanName,
                cleanEmail,
                cleanMessage,
                clientIp,
                Instant.now(),
                false
        );

        submission = repository.save(submission);

        emailSender.sendContactEmail(cleanName, cleanEmail, cleanMessage);
        submission.setEmailDelivered(true);
        repository.save(submission);

        return ContactResponse.accepted("Message received and forwarded.");
    }
}
