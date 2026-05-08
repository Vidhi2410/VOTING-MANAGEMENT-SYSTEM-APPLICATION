# 🗳️ Voting Management System (VMS)

A full-featured, professional-grade **Java Swing desktop application** for managing elections, voters, candidates, and results — complete with database integration, unit/integration testing, and build management.

---

## 📋 Table of Contents
- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Setup & Run](#setup--run)
- [UML Diagrams](#uml-diagrams)
- [Database Schema](#database-schema)
- [Testing](#testing)
- [Git Workflow](#git-workflow)
- [Build & Artifactory](#build--artifactory)

---

## ✨ Features

| Module | Description |
|--------|-------------|
| **Dashboard** | Live stats: total voters, turnout %, active elections, donut chart |
| **Elections** | Full CRUD — create, edit, delete elections with status management |
| **Candidates** | Add/edit candidates per election with party, symbol, bio |
| **Voters** | Register, search, edit voters; duplicate email/phone validation |
| **Cast Vote** | Voter code verification → election selection → candidate selection → vote |
| **Results** | Interactive bar chart + ranked results table with percentages |
| **Audit Log** | Immutable log of all system actions (votes, registrations, edits) |

---

## 🏗️ Architecture

```
VotingManagementSystem
├── Presentation Layer  (com.vms.ui)       — Java Swing panels + custom components
├── Service Layer       (com.vms.service)  — Business logic, validation, transactions
├── DAO Layer           (com.vms.dao)      — JDBC data access objects
├── Model Layer         (com.vms.model)    — POJOs: Voter, Election, Candidate, Vote
└── Utility Layer       (com.vms.util)     — DatabaseUtil, ThemeConstants
```

**Design Pattern:** MVC (Model-View-Controller) with DAO pattern

---

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Language  | Java 17 |
| GUI       | Java Swing (custom painted components) |
| Database  | SQLite (embedded via sqlite-jdbc) |
| Testing   | JUnit 5 (Jupiter) |
| Build     | Maven 3.x |
| Coverage  | JaCoCo |
| VCS       | Git / GitHub |
| Artifacts | Maven Central / JFrog Artifactory |

---

## 📁 Project Structure

```
VotingManagementSystem/
├── src/
│   ├── main/
│   │   ├── java/com/vms/
│   │   │   ├── Main.java                  ← Entry point
│   │   │   ├── SplashScreen.java          ← Startup splash
│   │   │   ├── model/                     ← POJOs
│   │   │   │   ├── Voter.java
│   │   │   │   ├── Election.java
│   │   │   │   ├── Candidate.java
│   │   │   │   └── Vote.java
│   │   │   ├── dao/                       ← Data Access Objects
│   │   │   │   ├── VoterDAO.java
│   │   │   │   ├── ElectionDAO.java
│   │   │   │   ├── CandidateDAO.java
│   │   │   │   └── VoteDAO.java
│   │   │   ├── service/                   ← Business Logic
│   │   │   │   ├── VoterService.java
│   │   │   │   └── VotingService.java
│   │   │   ├── ui/
│   │   │   │   ├── MainFrame.java         ← Main window + sidebar nav
│   │   │   │   ├── panels/                ← One panel per screen
│   │   │   │   │   ├── DashboardPanel.java
│   │   │   │   │   ├── ElectionPanel.java
│   │   │   │   │   ├── CandidatePanel.java
│   │   │   │   │   ├── VoterPanel.java
│   │   │   │   │   ├── CastVotePanel.java
│   │   │   │   │   ├── ResultsPanel.java
│   │   │   │   │   └── AuditLogPanel.java
│   │   │   │   └── components/            ← Reusable custom UI
│   │   │   │       ├── StyledButton.java
│   │   │   │       ├── StyledTextField.java
│   │   │   │       └── StatCard.java
│   │   │   └── util/
│   │   │       ├── DatabaseUtil.java      ← Connection + init + seeding
│   │   │       └── ThemeConstants.java    ← Color palette + fonts
│   │   └── resources/
│   └── test/
│       └── java/com/vms/service/
│           ├── VoterServiceTest.java      ← Unit tests (JUnit 5)
│           └── VotingServiceIntegrationTest.java  ← Integration tests
├── sql/
│   └── schema.sql                         ← Full DDL + seed data
├── docs/
│   ├── UML_Class_Diagram.md
│   └── UML_Sequence_Diagram.md
├── pom.xml                                ← Maven build config
├── .gitignore
└── README.md
```

---

## 🚀 Setup & Run

### Prerequisites
- Java 17+ (JDK)
- Maven 3.8+

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/yourusername/VotingManagementSystem.git
cd VotingManagementSystem

# 2. Build the project
mvn clean package

# 3. Run the application
java -jar target/VotingManagementSystem.jar

# OR run directly with Maven
mvn exec:java -Dexec.mainClass="com.vms.Main"
```

### Default Login
- **Username:** `admin`
- **Password:** `admin123`

---

## 📊 UML Diagrams

### Class Diagram (Key Relationships)
```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│   Election  │1───*│  Candidate   │     │   Voter     │
│─────────────│     │──────────────│     │─────────────│
│ electionId  │     │ candidateId  │     │ voterId     │
│ title       │     │ fullName     │     │ voterCode   │
│ status      │     │ party        │     │ email       │
│ startDate   │     │ voteCount    │     │ hasVoted    │
└─────────────┘     └──────────────┘     └─────────────┘
       │1                   │*                  │1
       └──────────┬──────────┘                  │
                 │*                             │*
            ┌────┴──────┐                       │
            │   Vote    │───────────────────────┘
            │───────────│
            │ voteId    │
            │ votedAt   │
            └───────────┘
```

### Vote Casting Sequence
```
Voter     CastVotePanel   VotingService   VoteDAO       DB
  │            │                │            │            │
  │ enterCode  │                │            │            │
  │───────────►│                │            │            │
  │            │ verifyVoter()  │            │            │
  │            │───────────────►│            │            │
  │            │                │ getByCode()│            │
  │            │                │───────────►│            │
  │            │                │            │ SELECT     │
  │            │                │            │───────────►│
  │            │◄───────────────│            │            │
  │ selectElection             │            │            │
  │───────────►│                │            │            │
  │ selectCandidate            │            │            │
  │───────────►│                │            │            │
  │ castVote() │                │            │            │
  │───────────►│ castVote(code,eid,cid)      │            │
  │            │───────────────►│            │            │
  │            │                │ (transaction)           │
  │            │                │───────────►│ INSERT vote│
  │            │                │            │ UPDATE candidate.votes
  │            │                │            │ UPDATE voter.hasVoted
  │            │◄── success ────│            │            │
  │  "✓ Vote Recorded!"         │            │            │
  │◄───────────│                │            │            │
```

---

## 🗄️ Database Schema

The system uses **SQLite** (embedded — no server needed). Schema auto-initializes on first run.

Tables: `voters`, `elections`, `candidates`, `votes`, `admins`, `audit_log`

Full DDL: [`sql/schema.sql`](sql/schema.sql)

---

## 🧪 Testing

### Run all tests
```bash
mvn test
```

### Generate coverage report
```bash
mvn verify
# Report at: target/site/jacoco/index.html
```

### Test Coverage
| Class | Tests | Type |
|-------|-------|------|
| `VoterService` | 10 tests | Unit |
| `VotingService` | 8 tests | Integration |

Tests cover: valid registration, duplicate detection, validation errors, vote casting, double-vote prevention, dashboard stats.

---

## 📋 Git Workflow

```bash
# Initialize repo
git init
git add .
git commit -m "feat: Initial commit - Voting Management System v1.0.0"

# Feature branch workflow
git checkout -b feature/voter-module
# ... make changes ...
git add .
git commit -m "feat: Add voter registration with validation"
git push origin feature/voter-module

# Pull Request → Code Review → Merge to main

# Tags for releases
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0
```

### Commit Message Convention
- `feat:` New feature
- `fix:` Bug fix
- `test:` Adding tests
- `docs:` Documentation
- `refactor:` Code refactoring
- `chore:` Build/config changes

---

## 📦 Build & Artifactory

### Maven Build Commands
```bash
mvn clean          # Clean target directory
mvn compile        # Compile source code
mvn test           # Run unit tests
mvn package        # Build JAR
mvn verify         # Run integration tests + coverage
mvn deploy         # Deploy to Artifactory
```

### JFrog Artifactory Setup
1. Install JFrog Artifactory (local or cloud)
2. Create repository `libs-release-local`
3. Add credentials to `~/.m2/settings.xml`:
```xml
<settings>
  <servers>
    <server>
      <id>central</id>
      <username>admin</username>
      <password>your-password</password>
    </server>
  </servers>
</settings>
```
4. Run `mvn deploy` to publish artifacts

---

## 👥 Default Sample Data

| Voter Code | Name | Email |
|-----------|------|-------|
| VTR001 | Rahul Sharma | rahul.sharma@email.com |
| VTR002 | Sneha Patel | sneha.patel@email.com |
| VTR003 | Vikram Singh | vikram.singh@email.com |

---

## 📄 License
MIT License — free for educational use.

---
*Built with ❤️ using Java Swing + SQLite*
