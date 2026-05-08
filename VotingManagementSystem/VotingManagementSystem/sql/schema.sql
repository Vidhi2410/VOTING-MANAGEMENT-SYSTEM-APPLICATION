-- ============================================================
-- Voting Management System - Database Schema
-- Version: 1.0.0
-- Database: SQLite
-- ============================================================

-- Drop tables if they exist (for fresh setup)
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS votes;
DROP TABLE IF EXISTS candidates;
DROP TABLE IF EXISTS elections;
DROP TABLE IF EXISTS voters;
DROP TABLE IF EXISTS admins;

-- ============================================================
-- TABLE: voters
-- Stores registered voter information
-- ============================================================
CREATE TABLE voters (
    voter_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    voter_code     TEXT    UNIQUE NOT NULL,
    full_name      TEXT    NOT NULL,
    email          TEXT    UNIQUE NOT NULL,
    phone          TEXT,
    dob            TEXT,                          -- YYYY-MM-DD
    address        TEXT,
    has_voted      INTEGER DEFAULT 0,             -- 0=No, 1=Yes
    registered_at  TEXT    DEFAULT (datetime('now')),
    is_active      INTEGER DEFAULT 1              -- 0=Inactive, 1=Active
);

-- ============================================================
-- TABLE: elections
-- Stores election events
-- ============================================================
CREATE TABLE elections (
    election_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    title         TEXT    NOT NULL,
    description   TEXT,
    start_date    TEXT    NOT NULL,               -- YYYY-MM-DD
    end_date      TEXT    NOT NULL,               -- YYYY-MM-DD
    status        TEXT    DEFAULT 'Upcoming',     -- Upcoming|Active|Completed
    created_by    TEXT    DEFAULT 'Admin',
    created_at    TEXT    DEFAULT (datetime('now'))
);

-- ============================================================
-- TABLE: candidates
-- Stores candidates contesting in elections
-- ============================================================
CREATE TABLE candidates (
    candidate_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    election_id   INTEGER NOT NULL,
    full_name     TEXT    NOT NULL,
    party         TEXT    NOT NULL,
    symbol        TEXT,
    bio           TEXT,
    photo_path    TEXT,
    vote_count    INTEGER DEFAULT 0,
    FOREIGN KEY (election_id) REFERENCES elections(election_id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE: votes
-- Records each vote cast (immutable audit trail)
-- ============================================================
CREATE TABLE votes (
    vote_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    voter_id      INTEGER NOT NULL,
    election_id   INTEGER NOT NULL,
    candidate_id  INTEGER NOT NULL,
    voted_at      TEXT    DEFAULT (datetime('now')),
    ip_address    TEXT,
    FOREIGN KEY (voter_id)     REFERENCES voters(voter_id),
    FOREIGN KEY (election_id)  REFERENCES elections(election_id),
    FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id),
    UNIQUE (voter_id, election_id)                -- One vote per voter per election
);

-- ============================================================
-- TABLE: admins
-- System administrators
-- ============================================================
CREATE TABLE admins (
    admin_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    username   TEXT    UNIQUE NOT NULL,
    password   TEXT    NOT NULL,                  -- Store hashed in production!
    full_name  TEXT    NOT NULL,
    role       TEXT    DEFAULT 'Admin',           -- Admin|SuperAdmin
    last_login TEXT,
    is_active  INTEGER DEFAULT 1
);

-- ============================================================
-- TABLE: audit_log
-- Immutable log of all system actions
-- ============================================================
CREATE TABLE audit_log (
    log_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    action       TEXT    NOT NULL,
    performed_by TEXT,
    details      TEXT,
    logged_at    TEXT    DEFAULT (datetime('now'))
);

-- ============================================================
-- INDEXES for performance
-- ============================================================
CREATE INDEX idx_voters_email       ON voters(email);
CREATE INDEX idx_voters_code        ON voters(voter_code);
CREATE INDEX idx_votes_voter        ON votes(voter_id);
CREATE INDEX idx_votes_election     ON votes(election_id);
CREATE INDEX idx_candidates_election ON candidates(election_id);
CREATE INDEX idx_audit_action       ON audit_log(action);
CREATE INDEX idx_elections_status   ON elections(status);

-- ============================================================
-- SEED DATA
-- ============================================================
INSERT INTO admins(username,password,full_name,role)
VALUES('admin','admin123','System Administrator','SuperAdmin');

INSERT INTO elections(title,description,start_date,end_date,status) VALUES
('General Election 2025','National parliamentary elections','2025-11-01','2025-11-30','Active'),
('Student Union Elections','Annual student body elections','2025-09-15','2025-09-20','Completed'),
('Municipal Council 2026','City council elections','2026-03-01','2026-03-31','Upcoming');

INSERT INTO candidates(election_id,full_name,party,symbol,bio) VALUES
(1,'Rajesh Kumar Sharma','National Progress Party','Sun','15 years of public service'),
(1,'Priya Verma','Democratic Alliance','Lotus','Education & women empowerment advocate'),
(1,'Amit Singh Chauhan','People''s Voice Party','Hand','Rural development leader'),
(1,'Sunita Patel','United Front','Star','Former IAS officer, anti-corruption'),
(2,'Aryan Mehta','Progressive Students','Book','Digital campus initiative'),
(2,'Kavya Nair','Student Welfare Group','Pen','Mental health & academics'),
(2,'Rohan Gupta','Youth Forward','Torch','Sports facilities champion');

INSERT INTO voters(voter_code,full_name,email,phone,dob,address) VALUES
('VTR001','Rahul Sharma','rahul.sharma@email.com','9876543210','1990-05-15','123 Gandhi Nagar, Delhi'),
('VTR002','Sneha Patel','sneha.patel@email.com','9876543211','1992-08-22','456 Nehru Colony, Mumbai'),
('VTR003','Vikram Singh','vikram.singh@email.com','9876543212','1988-12-10','789 Shastri Road, Jaipur'),
('VTR004','Meera Joshi','meera.joshi@email.com','9876543213','1995-03-28','321 Tilak Marg, Pune'),
('VTR005','Arun Kumar','arun.kumar@email.com','9876543214','1987-07-04','654 Bose Street, Chennai');
