package com.ainexus.backend.service;

import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${MAIL_FROM}")
    private String fromEmail;

    @PostConstruct
    public void checkMailConfig() {
        System.out.println("MAIL_FROM configured: " + (fromEmail != null));
        System.out.println("MAIL_USERNAME present: " +
                (System.getenv("MAIL_USERNAME") != null));
        System.out.println("MAIL_PASSWORD present: " +
                (System.getenv("MAIL_PASSWORD") != null));
    }

    // ==========================================
    // 1. PASSWORD RESET OTP
    // ==========================================

    public void sendPasswordResetOtp(String recipientEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);
        message.setSubject("AI Nexus Portal - Password Reset OTP");

        message.setText(
                "Hello,\n\n" +
                        "We received a request to reset your AI Nexus Portal password.\n\n" +
                        "Your OTP is: " + otp + "\n\n" +
                        "This OTP is valid for 5 minutes.\n\n" +
                        "If you did not request this password reset, please ignore this email.\n\n" +
                        "Regards,\nAI Nexus Club"
        );

        mailSender.send(message);
    }

    // ==========================================
    // 2. PASSWORD CHANGED NOTIFICATION
    // ==========================================

    public void sendPasswordChangedNotification(String recipientEmail) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);
        message.setSubject("AI Nexus Portal - Password Changed Successfully");

        message.setText(
                "Hello,\n\n" +
                        "Your AI Nexus Portal account password was successfully changed.\n\n" +
                        "If you made this change, no further action is required.\n\n" +
                        "If you did not change your password, please contact AI Nexus Club support.\n\n" +
                        "Regards,\nAI Nexus Club"
        );

        mailSender.send(message);
    }

    // ==========================================
    // 3. CONTACT FORM MESSAGE
    // ==========================================

    public void sendContactMessage(
            String name,
            String senderEmail,
            String userMessage
    ) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo("ainexusclub@acropolis.in");
        message.setReplyTo(senderEmail);
        message.setSubject("AI Nexus Portal - New Contact Form Submission");

        message.setText(
                "A new message has been submitted through the AI Nexus website.\n\n" +
                        "Name: " + name + "\n" +
                        "Email: " + senderEmail + "\n\n" +
                        "Message:\n" + userMessage + "\n\n" +
                        "AI Nexus Portal\n" +
                        "Acropolis Institute of Technology and Research"
        );

        mailSender.send(message);
    }

    // ==========================================
    // 4. REGISTRATION CONFIRMATION (WITHOUT PDF)
    // ==========================================

    public void sendRegistrationConfirmation(
            String recipientName,
            String recipientEmail,
            String eventName,
            String eventDate,
            String teamName,
            String ticketCode
    ) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);

        message.setSubject(
                "Registration Confirmed - " + eventName + " | AI Nexus"
        );

        message.setText(
                "Hello " + recipientName + ",\n\n" +

                        "Congratulations! Your registration has been successfully confirmed.\n\n" +

                        "Here are your registration details:\n\n" +

                        "Event: " + eventName + "\n" +
                        "Event Date: " + eventDate + "\n" +
                        "Team Name: " + teamName + "\n" +
                        "Your Ticket Code: " + ticketCode + "\n\n" +

                        "Please keep this email safe and retain your ticket code " +
                        "for event check-in.\n\n" +

                        "We look forward to seeing you at the event!\n\n" +

                        "Regards,\n" +
                        "AI Nexus Club\n" +
                        "Acropolis Institute of Technology and Research"
        );

        mailSender.send(message);
    }

    // ==========================================
    // 5. REGISTRATION CONFIRMATION WITH PDF
    // ==========================================

    public void sendRegistrationConfirmationWithAttachment(
            String recipientName,
            String recipientEmail,
            String eventName,
            String eventDate,
            String teamName,
            String ticketCode,
            byte[] pdfBytes
    ) throws MessagingException {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IllegalArgumentException(
                    "Hall ticket PDF cannot be empty"
            );
        }

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                message,
                true,
                StandardCharsets.UTF_8.name()
        );

        helper.setFrom(fromEmail);
        helper.setTo(recipientEmail);

        helper.setSubject(
                "Your Hall Ticket - " + eventName + " | AI Nexus"
        );

        helper.setText(
                "Hello " + recipientName + ",\n\n" +

                        "Congratulations! Your registration has been successfully confirmed.\n\n" +

                        "Here are your registration details:\n\n" +

                        "Event: " + eventName + "\n" +
                        "Event Date: " + eventDate + "\n" +
                        "Team Name: " + teamName + "\n" +
                        "Ticket Code: " + ticketCode + "\n\n" +

                        "Your individual hall ticket is attached to this email as a PDF.\n\n" +

                        "Please download your hall ticket and carry it during event entry. " +
                        "The QR code on the ticket will be used for verification.\n\n" +

                        "We look forward to seeing you at the event!\n\n" +

                        "Regards,\n" +
                        "AI Nexus Club\n" +
                        "Acropolis Institute of Technology and Research"
        );

        helper.addAttachment(
                "AI-Nexus-Hall-Ticket.pdf",
                new ByteArrayResource(pdfBytes),
                "application/pdf"
        );

        mailSender.send(message);
    }

    // ==========================================
    // 6. ADMIN LOGIN OTP
    // ==========================================

    public void sendAdminOtp(String recipientEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);

        message.setSubject("AI Nexus Portal - Admin Login OTP");

        message.setText(
                "Hello Admin,\n\n" +
                        "Your OTP for AI Nexus Portal administrator login is:\n\n" +
                        otp + "\n\n" +
                        "This OTP is valid for 5 minutes.\n\n" +
                        "If you did not initiate this login, please ignore this email.\n\n" +
                        "Regards,\n" +
                        "AI Nexus Club"
        );

        mailSender.send(message);
    }


    public void sendLoginOtp(String recipientEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);

        message.setSubject("AI Nexus Portal - Login Verification OTP");

        message.setText(
                "Hello,\n\n" +
                        "A login attempt was made for your AI Nexus Portal account.\n\n" +
                        "Your login verification OTP is:\n\n" +
                        otp + "\n\n" +
                        "This OTP is valid for 5 minutes.\n\n" +
                        "Do not share this OTP with anyone.\n\n" +
                        "If you did not initiate this login, please ignore this email " +
                        "and consider changing your password.\n\n" +
                        "Regards,\n" +
                        "AI Nexus Club"
        );

        mailSender.send(message);
    }


    public void sendWelcomeEmail(String recipientName, String recipientEmail) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);

        message.setSubject("Welcome to AI Nexus Club! 🚀");

        message.setText(
                "Hello " + recipientName + "!\n\n" +

                        "WELCOME TO AI NEXUS CLUB!!! 🎉\n\n" +

                        "We're thrilled to have you on board!\n\n" +

                        "Your AI Nexus account has been successfully created. " +
                        "You are now part of a community passionate about " +
                        "Artificial Intelligence, Machine Learning, innovation, " +
                        "and technology.\n\n" +

                        "Here's what you can look forward to:\n\n" +
                        "• Explore upcoming technical events and hackathons.\n" +
                        "• Participate in exciting competitions.\n" +
                        "• Connect with fellow tech enthusiasts.\n" +
                        "• Be a part of the AI-driven innovation ecosystem.\n\n" +

                        "Stay curious. Keep building. Keep innovating!\n\n" +

                        "Once again, welcome aboard!\n\n" +

                        "Regards,\n" +
                        "AI Nexus Club\n" +
                        "Acropolis Institute of Technology and Research"
        );

        mailSender.send(message);
    }


    public void sendPendingRegistrationEmail(
            String recipientName,
            String recipientEmail,
            String eventName,
            String eventDate,
            String teamName
    ) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(recipientEmail);

        message.setSubject(
                "Registration Received - " + eventName + " | AI Nexus"
        );

        message.setText(
                "Hello " + recipientName + ",\n\n" +

                        "WELCOME TO AI NEXUS CLUB! 🎉\n\n" +

                        "We've successfully received your registration.\n\n" +

                        "Here are your registration details:\n\n" +

                        "Event: " + eventName + "\n" +
                        "Event Date: " + eventDate + "\n" +
                        "Team Name: " + teamName + "\n\n" +

                        "PAYMENT STATUS: UNDER VERIFICATION\n\n" +

                        "Our team has received your payment details and " +
                        "is currently reviewing your transaction.\n\n" +

                        "You will receive another email with your hall ticket " +
                        "once your payment has been successfully verified.\n\n" +

                        "Please do not submit another registration while " +
                        "your current registration is under verification.\n\n" +

                        "Thank you for being part of AI Nexus Club!\n\n" +

                        "Regards,\n" +
                        "AI Nexus Club\n" +
                        "Acropolis Institute of Technology and Research"
        );

        mailSender.send(message);
    }


}
