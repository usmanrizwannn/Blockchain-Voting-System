# 🗳 Blockchain-Based Voting System
### Java Swing GUI | OOP Demonstration | University Project

---

## 📌 Project Overview

A blockchain-based electronic voting system built in Java using Swing GUI. The system demonstrates core OOP principles through a realistic election management application with cryptographic vote security.

**Technology Stack:** Java 11+, Java Swing, SHA-256 (built-in), CSV file storage

---

## 🚀 Quick Start

### Default Credentials
| Role  | ID        | Password   | Extra           |
|-------|-----------|------------|-----------------|
| Voter | V001–V005 | pass123    | —               |
| Admin | ADMIN001  | admin123   | Code: 2026|

---

## 🗂 Project Structure

```
BlockchainVoting/
├── src/main/java/voting/
│   ├── Main.java                          ← Entry point
│   ├── model/
│   │   ├── Person.java                    ← Abstract base class
│   │   ├── Voter.java                     ← Extends Person
│   │   ├── Admin.java                     ← Extends Person
│   │   ├── Candidate.java                 ← Election candidate
│   │   └── Vote.java                      ← Vote transaction
│   ├── blockchain/
│   │   ├── Block.java                     ← Single blockchain block
│   │   └── Blockchain.java                ← Chain management (Singleton)
│   ├── auth/
│   │   ├── Auditable.java                 ← Interface
│   │   ├── Validatable.java               ← Interface
│   │   └── AuthenticationService.java     ← Login/register logic
│   ├── election/
│   │   └── ElectionManager.java           ← Core election logic
│   ├── storage/
│   │   └── DatabaseManager.java           ← CSV file I/O (Singleton)
│   ├── exception/
│   │   ├── AuthenticationException.java
│   │   ├── DuplicateVoteException.java
│   │   └── ElectionException.java
│   ├── util/
│   │   └── HashUtil.java                  ← SHA-256 utility
│   └── gui/
│       ├── UITheme.java                   ← Styling constants
│       ├── LoginFrame.java                ← Login/Register screen
│       ├── VoterDashboard.java            ← Voter main screen
│       ├── VotingFrame.java               ← Cast vote screen
│       ├── AdminDashboard.java            ← Admin control panel
│       ├── CandidateViewerFrame.java      ← View candidates
│       └── ResultsFrame.java             ← Live results
└── data/                                  ← Auto-created on first run
    ├── voters.csv
    ├── admins.csv
    ├── candidates.csv
    └── blockchain.csv
```

---

## ⚙️ How to Run

### Option A: IntelliJ IDEA

1. Open IntelliJ → **File → Open** → select `BlockchainVoting/` folder
2. Right-click `src/main/java/` → **Mark Directory as → Sources Root**
3. Go to **File → Project Structure → Project → SDK** → select Java 11 or higher
4. Open `Main.java` → click the green ▶ **Run** button
5. The Login window will appear

### Option B: NetBeans

1. **File → New Project → Java with Ant → Java Application**
2. Uncheck "Create Main Class"
3. Copy all `.java` files into `src/` maintaining the package folder structure
4. Right-click project → **Run** (NetBeans auto-finds `main()`)

### Option C: Command Line (javac)

```bash
# Navigate to project root
cd BlockchainVoting

# Compile all Java files
find src -name "*.java" | xargs javac -d out/

# Run
java -cp out voting.Main
```

---

## 🧪 Sample Test Scenarios

### Scenario 1: Voter Casts a Vote
1. Run the app → Login as `V001` / `pass123`
2. Click **"Cast Your Vote"**
3. Select any candidate and click **"Submit Vote"**
4. View your vote confirmation with blockchain block details

### Scenario 2: Admin Adds a Candidate
1. Login as admin: `ADMIN001` / `admin123` / `2026`
2. Go to **"Add Candidate"** tab
3. Fill in ID, Name, Party, Symbol
4. Click **"Add Candidate"**

### Scenario 3: View Blockchain
1. Login as admin
2. Go to **"Blockchain Viewer"** tab
3. View all blocks with hash values and previous hash links

### Scenario 4: Validate Blockchain
1. Admin Dashboard → **"Election Control"** tab
2. Click **"Validate Blockchain"** — should show ✅ VALID

### Scenario 5: Duplicate Vote Prevention
1. Login as V001 and vote
2. Try to vote again — system will show error and block access

---

## 📊 OOP Concepts Reference

| Concept              | Where Used                                        |
|----------------------|---------------------------------------------------|
| Abstraction          | `Person` abstract class                           |
| Encapsulation        | All model classes (private fields + getters)      |
| Inheritance          | `Voter`, `Admin` extend `Person`                  |
| Polymorphism         | `getRole()`, `getDashboardTitle()` overridden      |
| Composition          | `Block` has-a `Vote`, `Blockchain` has-a `Block`  |
| Interfaces           | `Auditable`, `Validatable` on AuthenticationService|
| Method Overloading   | Constructors in `Voter`, `Admin`, `Candidate`     |
| Method Overriding    | `toString()`, `getRole()` in each subclass        |
| Static Members       | `totalPersons`, `getInstance()`, constants        |
| Exception Handling   | `DuplicateVoteException`, `ElectionException`     |

---

## 🔒 Blockchain Mechanism

Each vote goes through this process:

```
Voter submits vote
       ↓
Vote object created (VoteID, VoterID, CandidateID, Timestamp)
       ↓
Block created (index, timestamp, vote, previousHash)
       ↓
Mining: Nonce incremented until hash starts with "00"
       ↓
Block added to chain
       ↓
Blockchain saved to CSV file
```

**Hash Formula:**  
`SHA256(index + timestamp + voteData + previousHash + nonce)`

---

## 📁 Data Storage Format

### voters.csv
```
V001,Ali Hassan,ali@email.com,pass123,12345-1111111-1,false,NONE
```

### candidates.csv
```
C001,Ahmed Khan,Progressive Alliance,🦁,Fighting for economy,3,true
```

### blockchain.csv
```
0|2026-01-01 10:00:00|GENESIS BLOCK|0000...|00abc...|42|NULL,...
1|2026-01-01 10:05:00|VoteID:VOTE-0001|...|00def...|87|VOTE-0001,...
```

---

## ⚠️ Known Limitations

1. SHA-256 hashing is secure, but mining difficulty is low (2 zeros) — purely educational
2. No network component — all local, single-machine system
3. File-based storage is not concurrent (no multi-user simultaneous access)
4. Passwords stored as plain text (no bcrypt/hashing for simplicity)
5. No session timeout mechanism

---

## 🔮 Future Improvements

1. Password hashing using BCrypt
2. Network-based distributed blockchain
3. MySQL/PostgreSQL database backend
4. Digital signature verification for votes
5. QR code voter authentication
6. Email confirmation system
7. Real-time results with auto-refresh
