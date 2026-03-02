package org.example;

import org.example.Controller.EmailController;
import org.example.Dao.Impl.EmailDaoImpl;
import org.example.Model.Email;
import org.example.Service.EmailService;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static EmailController controller;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("   Welcome to EmailApp v1.0");
        System.out.println("=================================\n");

        initializeApplication();
        login();
        showMainMenu();
    }

    private static void initializeApplication() {
        String smtpHost = "smtp.gmail.com";
        int smtpPort = 587;
        String imapHost = "imap.gmail.com";
        int imapPort = 993;

        EmailService emailService = new EmailService(smtpHost, smtpPort, imapHost, imapPort, "", "");
        EmailDaoImpl emailDao = new EmailDaoImpl();
        controller = new EmailController(emailService, emailDao);
    }

    private static void login() {
        System.out.print("Enter your email address: ");
        String email = scanner.nextLine().trim();
        controller.setCurrentUser(email);
        System.out.println("Logged in as: " + email + "\n");
    }

    private static void showMainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Compose and Send Email");
            System.out.println("2. View Inbox");
            System.out.println("3. View Sent Items");
            System.out.println("4. View Email by ID");
            System.out.println("5. Delete Email");
            System.out.println("6. Mark Email as Read");
            System.out.println("7. Refresh Inbox");
            System.out.println("8. Show Unread Count");
            System.out.println("9. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> composeAndSendEmail();
                case "2" -> viewInbox();
                case "3" -> viewSentItems();
                case "4" -> viewEmailById();
                case "5" -> deleteEmail();
                case "6" -> markAsRead();
                case "7" -> refreshInbox();
                case "8" -> showUnreadCount();
                case "9" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void composeAndSendEmail() {
        System.out.print("To: ");
        String to = scanner.nextLine().trim();
        System.out.print("Subject: ");
        String subject = scanner.nextLine().trim();
        System.out.print("Body: ");
        String body = scanner.nextLine().trim();

        boolean success = controller.composeAndSendEmail(to, subject, body);
        if (success) {
            System.out.println("Email sent successfully!");
        } else {
            System.out.println("Failed to send email. Check your SMTP settings.");
        }
    }

    private static void viewInbox() {
        List<Email> emails = controller.getInbox();
        displayEmails(emails, "Inbox");
    }

    private static void viewSentItems() {
        List<Email> emails = controller.getSentItems();
        displayEmails(emails, "Sent Items");
    }

    private static void viewEmailById() {
        System.out.print("Enter Email ID: ");
        Long id = Long.parseLong(scanner.nextLine().trim());
        Email email = controller.getEmailById(id);
        if (email != null) {
            System.out.println("\n--- Email Details ---");
            System.out.println("ID: " + email.getId());
            System.out.println("From: " + email.getFrom());
            System.out.println("To: " + email.getTo());
            System.out.println("Subject: " + email.getSubject());
            System.out.println("Date: " + email.getSentDate());
            System.out.println("Read: " + (email.isRead() ? "Yes" : "No"));
            System.out.println("Body:\n" + email.getBody());
        } else {
            System.out.println("Email not found.");
        }
    }

    private static void deleteEmail() {
        System.out.print("Enter Email ID to delete: ");
        Long id = Long.parseLong(scanner.nextLine().trim());
        controller.deleteEmail(id);
        System.out.println("Email deleted successfully.");
    }

    private static void markAsRead() {
        System.out.print("Enter Email ID to mark as read: ");
        Long id = Long.parseLong(scanner.nextLine().trim());
        controller.markEmailAsRead(id);
        System.out.println("Email marked as read.");
    }

    private static void refreshInbox() {
        System.out.println("Refreshing inbox...");
        List<Email> emails = controller.refreshInbox();
        displayEmails(emails, "Refreshed Inbox");
    }

    private static void showUnreadCount() {
        int count = controller.getUnreadCount();
        System.out.println("Unread emails: " + count);
    }

    private static void displayEmails(List<Email> emails, String title) {
        System.out.println("\n--- " + title + " ---");
        if (emails.isEmpty()) {
            System.out.println("No emails found.");
            return;
        }
        for (Email email : emails) {
            String status = email.isRead() ? "[Read]" : "[Unread]";
            System.out.printf("%d. %s From: %s | Subject: %s | Date: %s%n",
                    email.getId(), status, email.getFrom(), email.getSubject(), email.getSentDate());
        }
    }
}
