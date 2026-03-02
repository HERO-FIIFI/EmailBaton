package org.example.Dao;

import org.example.Model.Email;
import java.util.List;

public interface EmailDao {
    void save(Email email);
    Email findById(Long id);
    List<Email> findAll();
    List<Email> findByRecipient(String recipient);
    List<Email> findBySender(String sender);
    void delete(Long id);
    void markAsRead(Long id);
    void update(Email email);
}
