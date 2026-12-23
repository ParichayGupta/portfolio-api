package dev.parichay.portfolio.mail;

import dev.parichay.portfolio.config.AppProperties;
import java.util.List;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * HTTP-based email sender (e.g., Resend API) for hosting providers that block outbound SMTP ports.
 */
@Component
@ConditionalOnProperty(name = "app.mail.provider", havingValue = "http")
public class HttpEmailSender implements EmailSender {

    private final RestClient restClient;
    private final AppProperties appProperties;

    public HttpEmailSender(RestClient.Builder restClientBuilder, AppProperties appProperties) {
        this.restClient = restClientBuilder.build();
        this.appProperties = appProperties;
    }

    @Override
    public void sendContactEmail(String senderName, String senderEmail, String messageBody) {
        AppProperties.MailProperties mailProps = appProperties.mail();
        if (mailProps == null || mailProps.apiKey() == null || mailProps.apiKey().isBlank()) {
            throw new IllegalStateException("MAIL_API_KEY must be configured when app.mail.provider=http");
        }

        Map<String, Object> payload = Map.of(
                "from", mailProps.from(),
                "to", List.of(appProperties.contactTo()),
                "reply_to", senderEmail,
                "subject", String.format("Portfolio Contact from %s (%s)", senderName, senderEmail),
                "text", messageBody
        );

        restClient.post()
                .uri(mailProps.httpEndpoint())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + mailProps.apiKey())
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}
