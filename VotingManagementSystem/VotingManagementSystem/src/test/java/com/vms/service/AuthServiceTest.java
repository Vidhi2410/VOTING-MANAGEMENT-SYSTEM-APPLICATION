package com.vms.service;

import com.vms.util.DatabaseUtil;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for authentication logic (mirrors LoginFrame.authenticate())
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthServiceTest {

    @BeforeAll
    static void setup() {
        DatabaseUtil.initialize();
    }

    private boolean authenticate(String username, String password) throws SQLException {
        String sql = "SELECT COUNT(*) FROM admins WHERE username=? AND password=? AND is_active=1";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    @Test @Order(1)
    @DisplayName("Valid credentials should authenticate")
    void testValidLogin() throws SQLException {
        assertTrue(authenticate("admin", "admin123"), "Default admin login should succeed");
    }

    @Test @Order(2)
    @DisplayName("Wrong password should fail")
    void testWrongPassword() throws SQLException {
        assertFalse(authenticate("admin", "wrongpass"), "Wrong password should return false");
    }

    @Test @Order(3)
    @DisplayName("Non-existent user should fail")
    void testUnknownUser() throws SQLException {
        assertFalse(authenticate("ghost", "anything"), "Unknown user should return false");
    }

    @Test @Order(4)
    @DisplayName("Empty username should fail")
    void testEmptyUsername() throws SQLException {
        assertFalse(authenticate("", "admin123"), "Empty username should return false");
    }

    @Test @Order(5)
    @DisplayName("SQL injection attempt should fail gracefully")
    void testSqlInjection() throws SQLException {
        assertFalse(authenticate("' OR '1'='1", "' OR '1'='1"),
            "SQL injection should not bypass authentication");
    }
}
