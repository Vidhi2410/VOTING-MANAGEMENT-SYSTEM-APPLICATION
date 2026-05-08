package com.vms.util;

import java.sql.*;
import java.io.*;
import java.util.logging.*;

/**
 * Database utility for connection management.
 * Uses SQLite for embedded storage.
 */
public class DatabaseUtil {
    private static final Logger LOG = Logger.getLogger(DatabaseUtil.class.getName());
    private static final String DB_URL = "jdbc:sqlite:voting_system.db";
    private static Connection connection;

    public static void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            createTables();
            seedData();
            LOG.info("Database initialized successfully.");
        } catch (Exception e) {
            LOG.severe("DB init error: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cannot get DB connection", e);
        }
        return connection;
    }

    private static void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Voters table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS voters (
                voter_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                voter_code  TEXT UNIQUE NOT NULL,
                full_name   TEXT NOT NULL,
                email       TEXT UNIQUE NOT NULL,
                phone       TEXT,
                dob         TEXT,
                address     TEXT,
                has_voted   INTEGER DEFAULT 0,
                registered_at TEXT DEFAULT (datetime('now')),
                is_active   INTEGER DEFAULT 1
            )
        """);

        // Elections table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS elections (
                election_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                title         TEXT NOT NULL,
                description   TEXT,
                start_date    TEXT NOT NULL,
                end_date      TEXT NOT NULL,
                status        TEXT DEFAULT 'Upcoming',
                created_by    TEXT DEFAULT 'Admin',
                created_at    TEXT DEFAULT (datetime('now'))
            )
        """);

        // Candidates table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS candidates (
                candidate_id  INTEGER PRIMARY KEY AUTOINCREMENT,
                election_id   INTEGER NOT NULL,
                full_name     TEXT NOT NULL,
                party         TEXT NOT NULL,
                symbol        TEXT,
                bio           TEXT,
                photo_path    TEXT,
                vote_count    INTEGER DEFAULT 0,
                FOREIGN KEY (election_id) REFERENCES elections(election_id)
            )
        """);

        // Votes table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS votes (
                vote_id       INTEGER PRIMARY KEY AUTOINCREMENT,
                voter_id      INTEGER NOT NULL,
                election_id   INTEGER NOT NULL,
                candidate_id  INTEGER NOT NULL,
                voted_at      TEXT DEFAULT (datetime('now')),
                ip_address    TEXT,
                FOREIGN KEY (voter_id)    REFERENCES voters(voter_id),
                FOREIGN KEY (election_id) REFERENCES elections(election_id),
                FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id),
                UNIQUE (voter_id, election_id)
            )
        """);

        // Admin users table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS admins (
                admin_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                username   TEXT UNIQUE NOT NULL,
                password   TEXT NOT NULL,
                full_name  TEXT NOT NULL,
                role       TEXT DEFAULT 'Admin',
                last_login TEXT,
                is_active  INTEGER DEFAULT 1
            )
        """);

        // Audit log table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS audit_log (
                log_id     INTEGER PRIMARY KEY AUTOINCREMENT,
                action     TEXT NOT NULL,
                performed_by TEXT,
                details    TEXT,
                logged_at  TEXT DEFAULT (datetime('now'))
            )
        """);

        stmt.close();
    }

    private static void seedData() throws SQLException {
        // Check if already seeded
        Statement check = connection.createStatement();
        ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM admins");
        if (rs.next() && rs.getInt(1) > 0) { rs.close(); check.close(); return; }
        rs.close(); check.close();

        Statement s = connection.createStatement();

        // Default admin
        s.execute("INSERT INTO admins(username,password,full_name,role) VALUES('admin','admin123','System Administrator','SuperAdmin')");

        // Sample elections
        s.execute("""
            INSERT INTO elections(title,description,start_date,end_date,status) VALUES
            ('General Election 2025','National parliamentary elections for all constituencies','2025-11-01','2025-11-30','Active'),
            ('Student Union Elections','Annual student body elections for the academic year','2025-09-15','2025-09-20','Completed'),
            ('Municipal Council 2026','City council elections for all wards','2026-03-01','2026-03-31','Upcoming')
        """);

        // Candidates for election 1
        s.execute("""
            INSERT INTO candidates(election_id,full_name,party,symbol,bio) VALUES
            (1,'Rajesh Kumar Sharma','National Progress Party','Sun','Experienced politician with 15 years of service'),
            (1,'Priya Verma','Democratic Alliance','Lotus','Advocate for education and women empowerment'),
            (1,'Amit Singh Chauhan','People''s Voice Party','Hand','Grassroots leader focused on rural development'),
            (1,'Sunita Patel','United Front','Star','Former IAS officer, anti-corruption crusader')
        """);

        // Candidates for election 2
        s.execute("""
            INSERT INTO candidates(election_id,full_name,party,symbol,bio) VALUES
            (2,'Aryan Mehta','Progressive Students','Book','Tech enthusiast, wants digital campus'),
            (2,'Kavya Nair','Student Welfare Group','Pen','Focuses on mental health and academic support'),
            (2,'Rohan Gupta','Youth Forward','Torch','Sports champion, wants better facilities')
        """);

        // Sample voters
        s.execute("""
            INSERT INTO voters(voter_code,full_name,email,phone,dob,address) VALUES
            ('VTR001','Rahul Sharma','rahul.sharma@email.com','9876543210','1990-05-15','123 Gandhi Nagar, Delhi'),
            ('VTR002','Sneha Patel','sneha.patel@email.com','9876543211','1992-08-22','456 Nehru Colony, Mumbai'),
            ('VTR003','Vikram Singh','vikram.singh@email.com','9876543212','1988-12-10','789 Shastri Road, Jaipur'),
            ('VTR004','Meera Joshi','meera.joshi@email.com','9876543213','1995-03-28','321 Tilak Marg, Pune'),
            ('VTR005','Arun Kumar','arun.kumar@email.com','9876543214','1987-07-04','654 Bose Street, Chennai')
        """);

        s.close();
    }

    public static void logAction(String action, String performedBy, String details) {
        try {
            PreparedStatement ps = getConnection().prepareStatement(
                "INSERT INTO audit_log(action,performed_by,details) VALUES(?,?,?)");
            ps.setString(1, action);
            ps.setString(2, performedBy);
            ps.setString(3, details);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            LOG.warning("Audit log failed: " + e.getMessage());
        }
    }

    public static void close() {
        try { if (connection != null) connection.close(); }
        catch (SQLException e) { LOG.warning("Close error: " + e.getMessage()); }
    }
}
