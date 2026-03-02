package org.example.Service;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import org.example.Model.Email;

import java.io.File;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

public class EmailService {
    private final String smtpHost;
    private final int smtpPort;
    private final String username;
    private final String password;
    private final String imapHost;
    private final int imapPort;

    public EmailService(String smtpHost, int smtpPort, String imapHost, int imapPort,
                        String username, String password) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.imapHost = imapHost;
        this.imapPort = imapPort;
        this.username = username;
        this.password = password;
    }

    public boolean sendEmail(Email email) {
        return sendEmail(email, null, null);
    }

    public boolean sendEmail(Email email, List<String> ccRecipients, List<String> bccRecipients) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", String.valueOf(smtpPort));

        // Create session with authentication
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email.getTo()));

            if (ccRecipients != null && !ccRecipients.isEmpty()) {
                message.setRecipients(Message.RecipientType.CC, InternetAddress.parse(String.join(",", ccRecipients)));
            }
            if (bccRecipients != null && !bccRecipients.isEmpty()) {
                message.setRecipients(Message.RecipientType.BCC, InternetAddress.parse(String.join(",", bccRecipients)));
            }

            message.setSubject(email.getSubject());
            message.setText(email.getBody());

            Transport.send(message);
            System.out.println("Email sent successfully to: " + email.getTo());
            return true;
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
            return false;
        }
    }

    public boolean sendHtmlEmail(String to, String subject, String htmlBody) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", String.valueOf(smtpPort));

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setContent(htmlBody, "text/html; charset=utf-8");

            Transport.send(message);
            System.out.println("HTML email sent successfully to: " + to);
            return true;
        } catch (MessagingException e) {
            System.err.println("Failed to send HTML email: " + e.getMessage());
            return false;
        }
    }

    public boolean sendEmailWithAttachment(Email email, File attachment) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", String.valueOf(smtpPort));

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email.getTo()));
            message.setSubject(email.getSubject());

            Multipart multipart = new MimeMultipart();

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(email.getBody());
            multipart.addBodyPart(textPart);

            MimeBodyPart attachmentPart = new MimeBodyPart();
            attachmentPart.attachFile(attachment);
            multipart.addBodyPart(attachmentPart);

            message.setContent(multipart);
            Transport.send(message);
            System.out.println("Email with attachment sent successfully to: " + email.getTo());
            return true;
        } catch (Exception e) {
            System.err.println("Failed to send email with attachment: " + e.getMessage());
            return false;
        }
    }

    public CompletableFuture<Boolean> sendEmailAsync(Email email) {
        return CompletableFuture.supplyAsync(() -> sendEmail(email));
    }

    public List<Email> receiveEmails() {
        List<Email> emails = new java.util.ArrayList<>();
        Properties props = new Properties();
        props.put("mail.store.protocol", "imap");
        props.put("mail.imap.host", imapHost);
        props.put("mail.imap.port", String.valueOf(imapPort));
        props.put("mail.imap.ssl.enable", "true");

        try {
            Session session = Session.getInstance(props);
            Store store = session.getStore("imap");
            store.connect(imapHost, username, password);

            // Fetch messages from INBOX folder
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            Message[] messages = inbox.getMessages();
            for (Message message : messages) {
                Email email = new Email();
                email.setFrom(message.getFrom()[0].toString());
                email.setTo(username);
                email.setSubject(message.getSubject());
                email.setBody(message.getContent().toString());
                // Mark as unread if SEEN flag is not set
                email.setRead(!message.getFlags().contains(Flags.Flag.SEEN));
                emails.add(email);
            }

            inbox.close(false);
            store.close();
        } catch (Exception e) {
            System.err.println("Failed to receive emails: " + e.getMessage());
        }

        return emails;
    }

    public boolean validateEmailAddress(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email != null && email.matches(regex);
    }
}
