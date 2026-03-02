package org.example.Model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

public class EmailTest {

    @Test
    public void testEmailConstructor() {
        Email email = new Email("from@test.com", "to@test.com", "Test Subject", "Test Body");

        assertEquals("from@test.com", email.getFrom());
        assertEquals("to@test.com", email.getTo());
        assertEquals("Test Subject", email.getSubject());
        assertEquals("Test Body", email.getBody());
        assertFalse(email.isRead());
        assertTrue(email.isSent());
        assertNotNull(email.getSentDate());
    }

    @Test
    public void testEmailSettersAndGetters() {
        Email email = new Email();
        
        email.setId(1L);
        assertEquals(1L, email.getId());

        email.setFrom("newfrom@test.com");
        assertEquals("newfrom@test.com", email.getFrom());

        email.setTo("newto@test.com");
        assertEquals("newto@test.com", email.getTo());

        email.setSubject("New Subject");
        assertEquals("New Subject", email.getSubject());

        email.setBody("New Body");
        assertEquals("New Body", email.getBody());

        email.setRead(true);
        assertTrue(email.isRead());

        email.setSent(false);
        assertFalse(email.isSent());

        LocalDateTime customDate = LocalDateTime.of(2024, 1, 1, 12, 0);
        email.setSentDate(customDate);
        assertEquals(customDate, email.getSentDate());
    }

    @Test
    public void testEmailDefaultValues() {
        Email email = new Email();
        assertFalse(email.isRead());
        assertTrue(email.isSent());
        assertNotNull(email.getSentDate());
    }

    @Test
    public void testEmailToString() {
        Email email = new Email("from@test.com", "to@test.com", "Subject", "Body");
        email.setId(1L);
        
        String toString = email.toString();
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("from='from@test.com'"));
        assertTrue(toString.contains("to='to@test.com'"));
        assertTrue(toString.contains("subject='Subject'"));
    }
}
