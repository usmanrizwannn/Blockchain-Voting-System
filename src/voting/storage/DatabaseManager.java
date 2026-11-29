package voting.storage;

import voting.blockchain.Block;
import voting.blockchain.Blockchain;
import voting.model.Admin;
import voting.model.Candidate;
import voting.model.Vote;
import voting.model.Voter;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager handles all file I/O for the application.
 * Uses CSV files for simple, readable data storage.
 *
 * OOP Concepts Demonstrated:
 * - Encapsulation (file paths are private constants)
 * - Exception handling (try-catch-finally for file operations)
 * - Static members
 * - Composition (part of the application's service layer)
 */
public class DatabaseManager {

    // ENCAPSULATION: Private constants for file paths
    private static final String DATA_DIR       = "data/";
    private static final String VOTERS_FILE    = DATA_DIR + "voters.csv";
    private static final String ADMINS_FILE    = DATA_DIR + "admins.csv";
    private static final String CANDIDATES_FILE= DATA_DIR + "candidates.csv";
    private static final String BLOCKCHAIN_FILE= DATA_DIR + "blockchain.csv";

    // STATIC: singleton-like shared instance
    private static DatabaseManager instance = null;

    private DatabaseManager() {
        ensureDataDirectory();
        seedDefaultAdmin();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Creates the data directory if it doesn't exist.
     */
    private void ensureDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("Data directory created: " + DATA_DIR);
        }
    }

    /**
     * Seeds a default admin if no admins exist yet.
     */
    private void seedDefaultAdmin() {
        File adminFile = new File(ADMINS_FILE);
        if (!adminFile.exists() || adminFile.length() == 0) {
            Admin defaultAdmin = new Admin("ADMIN001", "System Admin", "admin@vote.pk",
                "admin123", "2026", 2);
            saveAdmin(defaultAdmin);
            System.out.println("Default admin seeded: ID=ADMIN001, Password=admin123, Code=2026");
        }
    }

    // ─────────────── VOTER OPERATIONS ───────────────

    public void saveVoter(Voter voter) {
        appendLine(VOTERS_FILE, voter.toCsv());
    }

    public List<Voter> getAllVoters() {
        List<Voter> voters = new ArrayList<>();
        List<String> lines = readLines(VOTERS_FILE);
        for (String line : lines) {
            Voter v = Voter.fromCsv(line);
            if (v != null) voters.add(v);
        }
        return voters;
    }

    public Voter getVoterById(String id) {
        for (Voter v : getAllVoters()) {
            if (v.getId().equalsIgnoreCase(id)) return v;
        }
        return null;
    }

    public boolean voterExists(String id) {
        return getVoterById(id) != null;
    }

    public boolean cnicExists(String cnic) {
        for (Voter v : getAllVoters()) {
            if (v.getCnic().equals(cnic)) return true;
        }
        return false;
    }

    /**
     * Updates a voter's record (rewrites the entire file).
     * EXCEPTION HANDLING: wraps file operations in try-catch
     */
    public void updateVoter(Voter updatedVoter) {
        List<Voter> voters = getAllVoters();
        List<String> lines = new ArrayList<>();
        for (Voter v : voters) {
            if (v.getId().equals(updatedVoter.getId())) {
                lines.add(updatedVoter.toCsv());
            } else {
                lines.add(v.toCsv());
            }
        }
        writeLines(VOTERS_FILE, lines);
    }

    // ─────────────── ADMIN OPERATIONS ───────────────

    public void saveAdmin(Admin admin) {
        appendLine(ADMINS_FILE, admin.toCsv());
    }

    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        for (String line : readLines(ADMINS_FILE)) {
            Admin a = Admin.fromCsv(line);
            if (a != null) admins.add(a);
        }
        return admins;
    }

    public Admin getAdminById(String id) {
        for (Admin a : getAllAdmins()) {
            if (a.getId().equalsIgnoreCase(id)) return a;
        }
        return null;
    }

    // ─────────────── CANDIDATE OPERATIONS ───────────────

    public void saveCandidate(Candidate candidate) {
        appendLine(CANDIDATES_FILE, candidate.toCsv());
    }

    public List<Candidate> getAllCandidates() {
        List<Candidate> candidates = new ArrayList<>();
        for (String line : readLines(CANDIDATES_FILE)) {
            Candidate c = Candidate.fromCsv(line);
            if (c != null) candidates.add(c);
        }
        return candidates;
    }

    public Candidate getCandidateById(String id) {
        for (Candidate c : getAllCandidates()) {
            if (c.getCandidateId().equals(id)) return c;
        }
        return null;
    }

    public boolean candidateExists(String id) {
        return getCandidateById(id) != null;
    }

    /**
     * Updates all candidates (rewrites file with updated vote counts)
     */
    public void updateAllCandidates(List<Candidate> candidates) {
        List<String> lines = new ArrayList<>();
        for (Candidate c : candidates) {
            lines.add(c.toCsv());
        }
        writeLines(CANDIDATES_FILE, lines);
    }

    // ─────────────── BLOCKCHAIN PERSISTENCE ───────────────

    /**
     * Saves entire blockchain to file.
     */
    public void saveBlockchain(Blockchain blockchain) {
        List<String> lines = new ArrayList<>();
        for (Block block : blockchain.getChain()) {
            lines.add(block.toCsv());
        }
        writeLines(BLOCKCHAIN_FILE, lines);
    }

    /**
     * Loads blockchain from file and restores it.
     */
    public void loadBlockchain(Blockchain blockchain) {
        List<Block> blocks = new ArrayList<>();
        List<String> lines = readLines(BLOCKCHAIN_FILE);

        if (lines.isEmpty()) {
            System.out.println("No saved blockchain found. Starting fresh.");
            return;
        }

        for (String line : lines) {
            Block b = Block.fromCsv(line);
            if (b != null) blocks.add(b);
        }

        if (!blocks.isEmpty()) {
            blockchain.loadChain(blocks);
        }
    }

    // ─────────────── FILE UTILITY METHODS ───────────────

    /**
     * Appends a single line to a file.
     * EXCEPTION HANDLING: try-catch for IOException
     */
    private void appendLine(String filePath, String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error writing to " + filePath + ": " + e.getMessage());
        }
    }

    /**
     * Reads all non-empty lines from a file.
     */
    private List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return lines;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading from " + filePath + ": " + e.getMessage());
        }
        return lines;
    }

    /**
     * Overwrites a file with a fresh set of lines.
     */
    private void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to " + filePath + ": " + e.getMessage());
        }
    }

    /**
     * Deletes all data files (for testing/reset purposes)
     */
    public void clearAllData() {
        new File(VOTERS_FILE).delete();
        new File(CANDIDATES_FILE).delete();
        new File(BLOCKCHAIN_FILE).delete();
        // Keep admins file
        System.out.println("All vote data cleared.");
    }
}
