package voting.exception;

/**
 * Thrown when an election-related operation is invalid.
 * E.g., voting when election is closed, or candidate not found.
 */
public class ElectionException extends RuntimeException {

    public ElectionException(String message) {
        super(message);
    }
}
