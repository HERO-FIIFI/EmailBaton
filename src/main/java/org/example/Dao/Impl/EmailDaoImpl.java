package org.example.Dao.Impl;

import org.example.Dao.EmailDao;
import org.example.Model.Email;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmailDaoImpl implements EmailDao {
    private final String jdbcUrl;
    private final String username;
    private final String password;

    public EmailDaoImpl(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
        initializeDatabase();
    }

    public EmailDaoImpl() {
        this("jdbc:h2:~/emailapp", "sa", "");
    }

    private void initializeDatabase() {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS emails (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                from_address VARCHAR(255) NOT NULL,
                to_address VARCHAR(255) NOT NULL,
                subject VARCHAR(255),
                body TEXT,
                sent_date TIMESTAMP,
                is_read BOOLEAN DEFAULT FALSE,
                is_sent BOOLEAN DEFAULT TRUE
            )
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    @Override
    public void save(Email email) {
        String sql = """
            INSERT INTO emails (from_address, to_address, subject, body, sent_date, is_read, is_sent)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, email.getFrom());
            pstmt.setString(2, email.getTo());
            pstmt.setString(3, email.getSubject());
            pstmt.setString(4, email.getBody());
            pstmt.setTimestamp(5, Timestamp.valueOf(email.getSentDate()));
            pstmt.setBoolean(6, email.isRead());
            pstmt.setBoolean(7, email.isSent());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    email.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to save email: " + e.getMessage());
        }
    }

    @Override
    public Email findById(Long id) {
        String sql = "SELECT * FROM emails WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmail(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to find email by id: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Email> findAll() {
        String sql = "SELECT * FROM emails ORDER BY sent_date DESC";
        List<Email> emails = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                emails.add(mapResultSetToEmail(rs));
            }
        } catch (SQLException e) {
            System.err.println("Failed to find all emails: " + e.getMessage());
        }
        return emails;
    }

    @Override
    public List<Email> findByRecipient(String recipient) {
        String sql = "SELECT * FROM emails WHERE to_address = ? ORDER BY sent_date DESC";
        List<Email> emails = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, recipient);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    emails.add(mapResultSetToEmail(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to find emails by recipient: " + e.getMessage());
        }
        return emails;
    }

    @Override
    public List<Email> findBySender(String sender) {
        String sql = "SELECT * FROM emails WHERE from_address = ? ORDER BY sent_date DESC";
        List<Email> emails = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sender);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    emails.add(mapResultSetToEmail(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to find emails by sender: " + e.getMessage());
        }
        return emails;
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM emails WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to delete email: " + e.getMessage());
        }
    }

    @Override
    public void markAsRead(Long id) {
        String sql = "UPDATE emails SET is_read = TRUE WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to mark email as read: " + e.getMessage());
        }
    }

    @Override
    public void update(Email email) {
        String sql = """
            UPDATE emails 
            SET from_address = ?, to_address = ?, subject = ?, body = ?, 
                sent_date = ?, is_read = ?, is_sent = ?
            WHERE id = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email.getFrom());
            pstmt.setString(2, email.getTo());
            pstmt.setString(3, email.getSubject());
            pstmt.setString(4, email.getBody());
            pstmt.setTimestamp(5, Timestamp.valueOf(email.getSentDate()));
            pstmt.setBoolean(6, email.isRead());
            pstmt.setBoolean(7, email.isSent());
            pstmt.setLong(8, email.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to update email: " + e.getMessage());
        }
    }

    private Email mapResultSetToEmail(ResultSet rs) throws SQLException {
        Email email = new Email();
        email.setId(rs.getLong("id"));
        email.setFrom(rs.getString("from_address"));
        email.setTo(rs.getString("to_address"));
        email.setSubject(rs.getString("subject"));
        email.setBody(rs.getString("body"));
        email.setSentDate(rs.getTimestamp("sent_date").toLocalDateTime());
        email.setRead(rs.getBoolean("is_read"));
        email.setSent(rs.getBoolean("is_sent"));
        return email;
    }
}
