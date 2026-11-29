package voting.model;

/**
 * Candidate represents a person who can receive votes.
 * 
 * OOP Concepts Demonstrated:
 * - Encapsulation (private voteCount hidden from outside)
 * - Composition (Candidate has-a party, has-a symbol)
 * - Static members
 */
public class Candidate {

    private String candidateId;
    private String name;
    private String party;
    private String symbol;          // e.g., 🦁 Lion, 🌹 Rose (used in display)
    private String description;
    private int voteCount;          // ENCAPSULATION: hidden, changed only through methods
    private boolean isActive;

    // STATIC counter
    private static int totalCandidates = 0;

    /**
     * CONSTRUCTOR OVERLOADING: Full constructor
     */
    public Candidate(String candidateId, String name, String party, String symbol, String description) {
        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
        this.symbol = symbol;
        this.description = description;
        this.voteCount = 0;
        this.isActive = true;
        totalCandidates++;
    }

    /**
     * CONSTRUCTOR OVERLOADING: Simple constructor (no description)
     */
    public Candidate(String candidateId, String name, String party) {
        this(candidateId, name, party, "★", "No description provided.");
    }

    // ENCAPSULATION: Getters
    public String getCandidateId() { return candidateId; }
    public String getName()        { return name; }
    public String getParty()       { return party; }
    public String getSymbol()      { return symbol; }
    public String getDescription() { return description; }
    public int getVoteCount()      { return voteCount; }
    public boolean isActive()      { return isActive; }

    // ENCAPSULATION: Setters
    public void setName(String name)               { this.name = name; }
    public void setParty(String party)             { this.party = party; }
    public void setSymbol(String symbol)           { this.symbol = symbol; }
    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active)          { this.isActive = active; }

    /**
     * Controlled way to increment vote count (no direct access to voteCount)
     */
    public void incrementVote() {
        if (isActive) {
            this.voteCount++;
        }
    }

    /**
     * Sets vote count directly (used when loading from file/blockchain)
     */
    public void setVoteCount(int count) {
        this.voteCount = count;
    }

    /**
     * Calculates percentage of total votes
     */
    public double getVotePercentage(int totalVotes) {
        if (totalVotes == 0) return 0.0;
        return (double) voteCount / totalVotes * 100.0;
    }

    // STATIC METHODS
    public static int getTotalCandidates() { return totalCandidates; }
    public static void resetCounter()      { totalCandidates = 0; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s — Party: %s | Votes: %d",
            candidateId, symbol, name, party, voteCount);
    }

    /**
     * CSV serialization for file storage
     */
    public String toCsv() {
        return String.join(",",
            candidateId, name, party, symbol, description,
            String.valueOf(voteCount), String.valueOf(isActive)
        );
    }

    /**
     * STATIC FACTORY: Creates Candidate from CSV
     */
    public static Candidate fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 7) return null;
        Candidate c = new Candidate(parts[0], parts[1], parts[2], parts[3], parts[4]);
        c.setVoteCount(Integer.parseInt(parts[5]));
        c.setActive(Boolean.parseBoolean(parts[6]));
        return c;
    }
}
