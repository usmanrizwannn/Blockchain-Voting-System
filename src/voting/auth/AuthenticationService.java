package voting.auth;

import voting.exception.AuthenticationException;
import voting.model.Admin;
import voting.model.Person;
import voting.model.Voter;
import voting.storage.DatabaseManager;

import java.util.ArrayList;
import java.util.List;

/**
 * AuthenticationService manages voter/admin registration and login.
 *
 * OOP Concepts Demonstrated:
 * - Implements TWO interfaces (Auditable, Validatable) — Interface implementation
 * - Composition (has-a DatabaseManager)
 * - Static members
 * - Exception handling
 * - ArrayLists
 */
public class AuthenticationService implements Auditable, Validatable {

    // COMPOSITION: AuthenticationService has-a DatabaseManager
    private final DatabaseManager dbManager;

    // STATIC: currently logged-in person (shared across the app)
    private static Person currentUser = null;

    // Audit log: list of actions performed
    private final List<String> auditLog;

    // STATIC: tracks failed login attempts
    private static int failedAttempts = 0;

    public AuthenticationService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.auditLog = new ArrayList<>();
    }

    /**
     * Registers a new voter.
     *
     * EXCEPTION HANDLING: throws if ID already exists
     */
    public Voter registerVoter(String id, String name, String email, String password, String cnic) {
        // Validate input
        if (!validate(id) || name.trim().isEmpty() || password.trim().isEmpty()) {
            throw new AuthenticationException("Invalid registration data. Please fill all fields correctly.");
        }

        // Check for duplicate voter ID
        if (dbManager.voterExists(id)) {
            throw new AuthenticationException("Voter ID '" + id + "' is already registered.");
        }

        // Check for duplicate CNIC
        if (dbManager.cnicExists(cnic)) {
            throw new AuthenticationException("CNIC '" + cnic + "' is already registered with another voter.");
        }

        Voter voter = new Voter(id, name, email, password, cnic);
        dbManager.saveVoter(voter);
        logAction("VOTER_REGISTERED", id);
        return voter;
    }

    /**
     * Authenticates a voter by ID and password.
     *
     * EXCEPTION HANDLING: throws AuthenticationException on failure
     * POLYMORPHISM: returns Person (could be Voter or Admin)
     */
    public Voter loginVoter(String id, String password) {
        Voter voter = dbManager.getVoterById(id);

        if (voter == null) {
            failedAttempts++;
            logAction("LOGIN_FAILED_UNKNOWN_ID", id);
            throw new AuthenticationException("No voter found with ID: " + id);
        }

        if (!voter.getPassword().equals(password)) {
            failedAttempts++;
            logAction("LOGIN_FAILED_WRONG_PWD", id);
            throw new AuthenticationException("Incorrect password for voter: " + id);
        }

        currentUser = voter;
        failedAttempts = 0;
        logAction("VOTER_LOGIN_SUCCESS", id);
        return voter;
    }

    /**
     * Authenticates an admin.
     */
    public Admin loginAdmin(String id, String password, String adminCode) {
        Admin admin = dbManager.getAdminById(id);

        if (admin == null) {
            logAction("ADMIN_LOGIN_FAILED", id);
            throw new AuthenticationException("No admin found with ID: " + id);
        }

        if (!admin.getPassword().equals(password)) {
            logAction("ADMIN_WRONG_PWD", id);
            throw new AuthenticationException("Incorrect admin password.");
        }

        if (!admin.getAdminCode().equals(adminCode)) {
            logAction("ADMIN_WRONG_CODE", id);
            throw new AuthenticationException("Incorrect admin security code.");
        }

        currentUser = admin;
        logAction("ADMIN_LOGIN_SUCCESS", id);
        return admin;
    }

    /**
     * Logs out current user.
     */
    public void logout() {
        if (currentUser != null) {
            logAction("LOGOUT", currentUser.getId());
            currentUser = null;
        }
    }

    // STATIC METHODS: access shared state
    public static Person getCurrentUser()   { return currentUser; }
    public static int getFailedAttempts()   { return failedAttempts; }
    public static boolean isLoggedIn()      { return currentUser != null; }

    // --- INTERFACE IMPLEMENTATIONS ---

    /**
     * INTERFACE: Auditable.logAction implementation
     */
    @Override
    public void logAction(String action, String entityId) {
        String entry = java.time.LocalDateTime.now() + " | " + action + " | " + entityId;
        auditLog.add(entry);
        System.out.println("[AUDIT] " + entry);
    }

    /**
     * INTERFACE: Auditable.getAuditSummary implementation
     */
    @Override
    public String getAuditSummary() {
        StringBuilder sb = new StringBuilder("=== AUDIT LOG ===\n");
        for (String entry : auditLog) {
            sb.append(entry).append("\n");
        }
        return sb.toString();
    }

    /**
     * INTERFACE: Auditable.clearLog implementation
     */
    @Override
    public void clearLog() {
        auditLog.clear();
    }

    /**
     * INTERFACE: Validatable.validate — validates voter ID format (alphanumeric, 4-12 chars)
     */
    @Override
    public boolean validate(String data) {
        if (data == null || data.trim().isEmpty()) return false;
        return data.matches("[A-Za-z0-9_-]{3,12}");
    }

    /**
     * INTERFACE: Validatable.getValidationMessage
     */
    @Override
    public String getValidationMessage() {
        return "ID must be 3-12 characters (letters, numbers, _ or - only).";
    }

    public List<String> getAuditLog() {
        return new ArrayList<>(auditLog);   // defensive copy
    }
}
