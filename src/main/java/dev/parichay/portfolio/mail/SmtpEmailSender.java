package dev.parichay.portfolio.mail;

import dev.parichay.portfolio.config.AppProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mail.provider", havingValue = "smtp", matchIfMissing = true)
public class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mailSender;
    private final AppProperties appProperties;

    public SmtpEmailSender(JavaMailSender mailSender, AppProperties appProperties) {
        this.mailSender = mailSender;
        this.appProperties = appProperties;
    }

    @Override
    public void sendContactEmail(String senderName, String senderEmail, String messageBody) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(appProperties.contactTo());
        if (appProperties.mail() != null && appProperties.mail().from() != null
                && !appProperties.mail().from().isBlank()) {
            mail.setFrom(appProperties.mail().from());
        }
        mail.setReplyTo(senderEmail);
        mail.setSubject(String.format("Portfolio Contact from %s (%s)", senderName, senderEmail));
        mail.setText(messageBody);
        mailSender.send(mail);
    }
}
