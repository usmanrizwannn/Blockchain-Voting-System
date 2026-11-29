package voting.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Vote represents a single voting transaction stored inside a blockchain block.
 *
 * OOP Concepts Demonstrated:
 * - Encapsulation (immutable-like: no setters after creation)
 * - Composition (Vote has-a timestamp)
 */
public class Vote {

    private final String voterId;           // Who voted
    private final String candidateId;       // Who they voted for
    private final String candidateName;     // Stored for easy display
    private final String timestamp;         // When the vote was cast
    private final String voteId;            // Unique vote identifier

    // STATIC: vote ID counter (simple auto-increment)
    private static int voteCounter = 0;

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Main constructor: creates a new Vote at the current time
     */
    public Vote(String voterId, String candidateId, String candidateName) {
        this.voteCounter++;
        this.voteId = "VOTE-" + String.format("%04d", voteCounter);
        this.voterId = voterId;
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    /**
     * CONSTRUCTOR OVERLOADING: Reconstruction constructor (loading from file/block)
     */
    public Vote(String voteId, String voterId, String candidateId, String candidateName, String timestamp) {
        this.voteId = voteId;
        this.voterId = voterId;
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.timestamp = timestamp;
    }

    // ENCAPSULATION: All getters, no setters (Vote is immutable after creation)
    public String getVoteId()        { return voteId; }
    public String getVoterId()       { return voterId; }
    public String getCandidateId()   { return candidateId; }
    public String getCandidateName() { return candidateName; }
    public String getTimestamp()     { return timestamp; }

    // STATIC
    public static int getVoteCounter()        { return voteCounter; }
    public static void setVoteCounter(int n)  { voteCounter = n; }

    /**
     * Returns vote data as a string (stored in blockchain block)
     */
    public String toBlockData() {
        return String.format("VoteID:%s|VoterID:%s|CandidateID:%s|Candidate:%s|Time:%s",
            voteId, voterId, candidateId, candidateName, timestamp);
    }

    /**
     * CSV format for file storage
     */
    public String toCsv() {
        return String.join(",", voteId, voterId, candidateId, candidateName, timestamp);
    }

    /**
     * STATIC FACTORY: Parse from CSV
     */
    public static Vote fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 5) return null;
        return new Vote(parts[0], parts[1], parts[2], parts[3], parts[4]);
    }

    @Override
    public String toString() {
        return String.format("Vote[%s]: Voter %s → %s (%s) at %s",
            voteId, voterId, candidateName, candidateId, timestamp);
    }
}
