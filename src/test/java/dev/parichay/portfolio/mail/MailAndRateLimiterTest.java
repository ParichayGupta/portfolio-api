package dev.parichay.portfolio.mail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import dev.parichay.portfolio.config.AppProperties;
import dev.parichay.portfolio.ratelimit.IpRateLimiter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class MailAndRateLimiterTest {

    @Mock
    private JavaMailSender javaMailSender;

    @Test
    void smtpEmailSenderSetsRecipientReplyToAndBody() {
        AppProperties props = new AppProperties(
                "parichaygupta93@gmail.com",
                new AppProperties.CorsProperties(List.of("http://localhost:5173")),
                new AppProperties.RateLimitProperties(5, 900),
                new AppProperties.MailProperties("smtp", "noreply@portfolio.dev", "", "")
        );

        SmtpEmailSender sender = new SmtpEmailSender(javaMailSender, props);
        sender.sendContactEmail("Bob", "bob@example.com", "Hello Parichay!");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(captor.capture());

        SimpleMailMessage mail = captor.getValue();
        assertThat(mail.getTo()).containsExactly("parichaygupta93@gmail.com");
        assertThat(mail.getReplyTo()).isEqualTo("bob@example.com");
        assertThat(mail.getText()).isEqualTo("Hello Parichay!");
    }

    @Test
    void httpEmailSenderPostsExpectedPayloadWithBearerToken() {
        AppProperties props = new AppProperties(
                "parichaygupta93@gmail.com",
                new AppProperties.CorsProperties(List.of("http://localhost:5173")),
                new AppProperties.RateLimitProperties(5, 900),
                new AppProperties.MailProperties(
                        "http",
                        "portfolio@example.com",
                        "https://api.resend.com/emails",
                        "test-api-key"
                )
        );

        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-api-key"))
                .andExpect(jsonPath("$.to[0]").value("parichaygupta93@gmail.com"))
                .andExpect(jsonPath("$.reply_to").value("bob@example.com"))
                .andExpect(jsonPath("$.text").value("Hello via HTTP API"))
                .andRespond(withSuccess("{\"id\":\"123\"}", MediaType.APPLICATION_JSON));

        HttpEmailSender sender = new HttpEmailSender(builder, props);
        sender.sendContactEmail("Bob", "bob@example.com", "Hello via HTTP API");
        server.verify();
    }

    @Test
    void ipRateLimiterEnforcesPerIpLimit() {
        Clock fixed = Clock.fixed(Instant.parse("2026-12-22T10:00:00Z"), ZoneOffset.UTC);
        IpRateLimiter limiter = new IpRateLimiter(2, 60, fixed);

        assertThat(limiter.tryConsume("10.0.0.1")).isTrue();
        assertThat(limiter.tryConsume("10.0.0.1")).isTrue();
        assertThat(limiter.tryConsume("10.0.0.1")).isFalse();
        assertThat(limiter.tryConsume("10.0.0.2")).isTrue();
    }
}
