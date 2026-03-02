package org.example.Controller;

import org.example.Dao.EmailDao;
import org.example.Model.Email;
import org.example.Service.EmailService;

import java.util.List;

public class EmailController {
    private final EmailService emailService;
    private final EmailDao emailDao;
    private String currentUserEmail;

    public EmailController(EmailService emailService, EmailDao emailDao) {
        this.emailService = emailService;
        this.emailDao = emailDao;
    }

    public void setCurrentUser(String email) {
        this.currentUserEmail = email;
    }

    public String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public boolean composeAndSendEmail(String to, String subject, String body) {
        Email email = new Email(currentUserEmail, to, subject, body);
        boolean sent = emailService.sendEmail(email);
        if (sent) {
            emailDao.save(email);
        }
        return sent;
    }

    public List<Email> getInbox() {
        return emailDao.findByRecipient(currentUserEmail);
    }

    public List<Email> getSentItems() {
        return emailDao.findBySender(currentUserEmail);
    }

    public List<Email> getAllEmails() {
        return emailDao.findAll();
    }

    public Email getEmailById(Long id) {
        Email email = emailDao.findById(id);
        if (email != null && !email.isRead()) {
            emailDao.markAsRead(id);
            email.setRead(true);
        }
        return email;
    }

    public void deleteEmail(Long id) {
        emailDao.delete(id);
    }

    public void markEmailAsRead(Long id) {
        emailDao.markAsRead(id);
    }

    public List<Email> refreshInbox() {
        List<Email> receivedEmails = emailService.receiveEmails();
        for (Email email : receivedEmails) {
            emailDao.save(email);
        }
        return getInbox();
    }

    public int getUnreadCount() {
        return (int) getInbox().stream().filter(email -> !email.isRead()).count();
    }
}
