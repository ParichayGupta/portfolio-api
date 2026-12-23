package dev.parichay.portfolio.mail;

public interface EmailSender {

    void sendContactEmail(String senderName, String senderEmail, String messageBody);
}
