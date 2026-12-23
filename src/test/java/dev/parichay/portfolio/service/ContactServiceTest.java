package dev.parichay.portfolio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import dev.parichay.portfolio.dto.ContactRequest;
import dev.parichay.portfolio.dto.ContactResponse;
import dev.parichay.portfolio.mail.EmailSender;
import dev.parichay.portfolio.model.ContactSubmission;
import dev.parichay.portfolio.repository.ContactSubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    @Mock
    private ContactSubmissionRepository repository;

    @Mock
    private EmailSender emailSender;

    @InjectMocks
    private ContactService contactService;

    @Test
    void savesSubmissionAndSendsEmailWhenPayloadIsLegitimate() {
        when(repository.save(any(ContactSubmission.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ContactRequest request = new ContactRequest(
                "  Alice  ",
                "alice@example.com",
                "  Interested in discussing backend engineering roles.  ",
                ""
        );

        ContactResponse response = contactService.processContact(request, "198.51.100.1");

        assertThat(response.status()).isEqualTo("accepted");
        verify(emailSender).sendContactEmail(
                "Alice",
                "alice@example.com",
                "Interested in discussing backend engineering roles."
        );

        ArgumentCaptor<ContactSubmission> captor = ArgumentCaptor.forClass(ContactSubmission.class);
        verify(repository, times(2)).save(captor.capture());
        ContactSubmission finalSaved = captor.getValue();
        assertThat(finalSaved.isEmailDelivered()).isTrue();
        assertThat(finalSaved.getClientIp()).isEqualTo("198.51.100.1");
    }

    @Test
    void silentlyIgnoresSubmissionWhenHoneypotIsFilled() {
        ContactRequest botRequest = new ContactRequest(
                "Bot",
                "bot@spam.example",
                "Buy cheap links right now!",
                "http://spam.example"
        );

        ContactResponse response = contactService.processContact(botRequest, "198.51.100.99");

        assertThat(response.status()).isEqualTo("accepted");
        verifyNoInteractions(repository);
        verifyNoInteractions(emailSender);
    }
}
