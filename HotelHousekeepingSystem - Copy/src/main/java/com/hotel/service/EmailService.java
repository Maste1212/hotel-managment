package com.hotel.service;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmailService {

    private static final Properties mailProps = new Properties();
    private static final ExecutorService executor = Executors.newFixedThreadPool(2);
    private static String username;
    private static String password;

    static {
        loadConfig();
    }

    private static void loadConfig() {
        try (InputStream input = EmailService.class.getClassLoader().getResourceAsStream("database.properties")) {
            Properties prop = new Properties();
            if (input != null) {
                prop.load(input);
                username = prop.getProperty("mail.username");
                password = prop.getProperty("mail.password");
                
                mailProps.put("mail.smtp.host", prop.getProperty("mail.smtp.host", "smtp.gmail.com"));
                mailProps.put("mail.smtp.port", prop.getProperty("mail.smtp.port", "587"));
                mailProps.put("mail.smtp.auth", prop.getProperty("mail.smtp.auth", "true"));
                mailProps.put("mail.smtp.starttls.enable", prop.getProperty("mail.smtp.starttls.enable", "true"));
            }
        } catch (Exception e) {
            System.err.println("Failed to load email configuration: " + e.getMessage());
        }
    }

    public static void sendWelcomeEmail(String toEmail, String guestName) {
        if (toEmail == null || toEmail.trim().isEmpty() || !toEmail.contains("@")) return;

        String subject = "Welcome to Our Hotel - Guest Admission Confirmed";
        String body = "Dear " + guestName + ",\n\n" +
                      "Your admission has been successfully processed. We are delighted to have you with us!\n\n" +
                      "Check-in Details:\n" +
                      "- Date: " + java.time.LocalDate.now() + "\n" +
                      "- Status: Confirmed\n\n" +
                      "If you have any special requests, please use our Guest Services portal.\n\n" +
                      "Best Regards,\n" +
                      "Hotel Management Team";

        sendEmailAsync(toEmail, subject, body);
    }

    public static void sendEmailAsync(String to, String subject, String body) {
        executor.submit(() -> {
            try {
                sendEmailSync(to, subject, body);
            } catch (Exception e) {
                System.err.println("Background email sending failed: " + e.getMessage());
            }
        });
    }

    private static void sendEmailSync(String to, String subject, String body) throws MessagingException {
        if (username == null || password == null || username.isEmpty()) {
            System.out.println("[STUB] Email sending skipped (No credentials configured). To: " + to);
            return;
        }

        Session session = Session.getInstance(mailProps, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(body);

        Transport.send(message);
        System.out.println("Email sent successfully to " + to);
    }
}
