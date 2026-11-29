package voting.exception;

/**
 * Custom Exception: thrown when a voter tries to vote more than once.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance (extends RuntimeException)
 * - Exception handling (custom exception types)
 * - Constructor overloading
 */
public class DuplicateVoteException extends RuntimeException {

    private final String voterId;

    public DuplicateVoteException(String voterId) {
        super("Voter '" + voterId + "' has already cast a vote. Duplicate voting is not allowed.");
        this.voterId = voterId;
    }

    public DuplicateVoteException(String voterId, String message) {
        super(message);
        this.voterId = voterId;
    }

    public String getVoterId() {
        return voterId;
    }
}
