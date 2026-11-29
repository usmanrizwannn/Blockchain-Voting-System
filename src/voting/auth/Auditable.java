package voting.auth;

/**
 * INTERFACE: Auditable defines a contract for classes that need audit/logging behavior.
 *
 * OOP Concepts Demonstrated:
 * - Interface (contract-based programming)
 * - Abstraction (defines WHAT to do, not HOW)
 * - Polymorphism (any class can implement this interface)
 */
public interface Auditable {

    /**
     * Logs an action performed by an entity.
     * @param action - description of the action
     * @param entityId - who performed it
     */
    void logAction(String action, String entityId);

    /**
     * Returns a summary audit string for display
     */
    String getAuditSummary();

    /**
     * Clears audit log
     */
    void clearLog();
}
