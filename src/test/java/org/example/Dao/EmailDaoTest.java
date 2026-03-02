package org.example.Dao;

import org.example.Dao.Impl.EmailDaoImpl;
import org.example.Model.Email;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EmailDaoTest {

    private EmailDao emailDao;

    @BeforeAll
    public void setUp() {
        emailDao = new EmailDaoImpl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "");
    }

    @BeforeEach
    public void clearDatabase() {
        emailDao.findAll().forEach(email -> emailDao.delete(email.getId()));
    }

    @Test
    public void testSaveAndFindById() {
        Email email = new Email("from@test.com", "to@test.com", "Test Subject", "Test Body");
        emailDao.save(email);

        assertNotNull(email.getId());
        Email found = emailDao.findById(email.getId());

        assertNotNull(found);
        assertEquals("from@test.com", found.getFrom());
        assertEquals("to@test.com", found.getTo());
        assertEquals("Test Subject", found.getSubject());
        assertEquals("Test Body", found.getBody());
    }

    @Test
    public void testFindAll() {
        emailDao.save(new Email("from1@test.com", "to@test.com", "Subject 1", "Body 1"));
        emailDao.save(new Email("from2@test.com", "to@test.com", "Subject 2", "Body 2"));

        List<Email> emails = emailDao.findAll();
        assertEquals(2, emails.size());
    }

    @Test
    public void testFindByRecipient() {
        emailDao.save(new Email("from@test.com", "recipient@test.com", "Subject", "Body"));
        emailDao.save(new Email("from@test.com", "other@test.com", "Subject", "Body"));

        List<Email> emails = emailDao.findByRecipient("recipient@test.com");
        assertEquals(1, emails.size());
        assertEquals("recipient@test.com", emails.get(0).getTo());
    }

    @Test
    public void testFindBySender() {
        emailDao.save(new Email("sender@test.com", "to@test.com", "Subject", "Body"));
        emailDao.save(new Email("other@test.com", "to@test.com", "Subject", "Body"));

        List<Email> emails = emailDao.findBySender("sender@test.com");
        assertEquals(1, emails.size());
        assertEquals("sender@test.com", emails.get(0).getFrom());
    }

    @Test
    public void testMarkAsRead() {
        Email email = new Email("from@test.com", "to@test.com", "Subject", "Body");
        emailDao.save(email);
        assertFalse(emailDao.findById(email.getId()).isRead());

        emailDao.markAsRead(email.getId());
        assertTrue(emailDao.findById(email.getId()).isRead());
    }

    @Test
    public void testUpdate() {
        Email email = new Email("from@test.com", "to@test.com", "Original Subject", "Original Body");
        emailDao.save(email);

        email.setSubject("Updated Subject");
        email.setBody("Updated Body");
        emailDao.update(email);

        Email updated = emailDao.findById(email.getId());
        assertEquals("Updated Subject", updated.getSubject());
        assertEquals("Updated Body", updated.getBody());
    }

    @Test
    public void testDelete() {
        Email email = new Email("from@test.com", "to@test.com", "Subject", "Body");
        emailDao.save(email);
        Long id = email.getId();

        assertNotNull(emailDao.findById(id));
        emailDao.delete(id);
        assertNull(emailDao.findById(id));
    }
}
