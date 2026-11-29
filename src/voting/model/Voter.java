package voting.model;

/**
 * INHERITANCE: Voter extends Person, inheriting all Person properties.
 * Adds voter-specific fields like CNIC and voting status.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance (extends Person)
 * - Method Overriding (getRole, getDashboardTitle, toString)
 * - Encapsulation (private fields)
 * - Use of 'super' keyword
 */
public class Voter extends Person {

    private String cnic;            // National ID
    private boolean hasVoted;       // Tracks if voter has already voted
    private String votedForId;      // Which candidate they voted for
    private boolean isRegistered;

    // STATIC MEMBER: total registered voters count
    private static int totalVoters = 0;

    /**
     * CONSTRUCTOR OVERLOADING: Full constructor using 'super' to call parent
     */
    public Voter(String id, String name, String email, String password, String cnic) {
        super(id, name, email, password);   // 'super' calls Person constructor
        this.cnic = cnic;
        this.hasVoted = false;
        this.votedForId = null;
        this.isRegistered = true;
        totalVoters++;
    }

    /**
     * CONSTRUCTOR OVERLOADING: Minimal constructor for quick registration
     */
    public Voter(String id, String name, String cnic) {
        super(id, name, "");        // calls Person(id, name, email) via this chain
        this.cnic = cnic;
        this.hasVoted = false;
        this.votedForId = null;
        this.isRegistered = false;
        totalVoters++;
    }

    // ABSTRACTION: Implementing abstract methods from Person
    @Override
    public String getRole() {
        return "VOTER";
    }

    @Override
    public String getDashboardTitle() {
        return "Voter Dashboard — " + getName();
    }

    // ENCAPSULATION: Getters
    public String getCnic()       { return cnic; }
    public boolean isHasVoted()   { return hasVoted; }
    public String getVotedForId() { return votedForId; }
    public boolean isRegistered() { return isRegistered; }

    // ENCAPSULATION: Setters
    public void setCnic(String cnic) { this.cnic = cnic; }
    public void setRegistered(boolean registered) { this.isRegistered = registered; }

    /**
     * Records that this voter has cast a vote.
     * Once set, hasVoted cannot be undone (prevents duplicate voting).
     */
    public void markAsVoted(String candidateId) {
        if (!this.hasVoted) {
            this.hasVoted = true;
            this.votedForId = candidateId;
        }
    }

    // STATIC METHOD
    public static int getTotalVoters()  { return totalVoters; }
    public static void resetCounter()   { totalVoters = 0; }

    /**
     * METHOD OVERRIDING: Overrides toString from Person (which itself overrode Object)
     */
    @Override
    public String toString() {
        return super.toString() + String.format(" | CNIC: %s | Voted: %s", cnic, hasVoted ? "Yes" : "No");
    }

    /**
     * Converts voter to CSV format for file storage
     */
    public String toCsv() {
        return String.join(",",
            getId(), getName(), getEmail(), getPassword(),
            cnic,
            String.valueOf(hasVoted),
            votedForId != null ? votedForId : "NONE"
        );
    }

    /**
     * STATIC FACTORY METHOD: Creates Voter from CSV line
     */
    public static Voter fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 7) return null;
        Voter v = new Voter(parts[0], parts[1], parts[2], parts[3], parts[4]);
        if (Boolean.parseBoolean(parts[5])) {
            v.markAsVoted(parts[6].equals("NONE") ? null : parts[6]);
        }
        return v;
    }
}
