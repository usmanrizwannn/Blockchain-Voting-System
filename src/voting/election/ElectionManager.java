package voting.election;

import voting.blockchain.Blockchain;
import voting.blockchain.Block;
import voting.exception.DuplicateVoteException;
import voting.exception.ElectionException;
import voting.model.Candidate;
import voting.model.Vote;
import voting.model.Voter;
import voting.storage.DatabaseManager;

import java.util.*;

/**
 * ElectionManager is the core service that manages the election process.
 * It coordinates between the Blockchain, Candidates, and Voters.
 *
 * OOP Concepts Demonstrated:
 * - Composition (has-a Blockchain, has-a DatabaseManager)
 * - Exception handling (DuplicateVoteException, ElectionException)
 * - ArrayLists, Maps
 * - Static members
 * - Method overloading
 */
public class ElectionManager {

    // COMPOSITION: has-a Blockchain and DatabaseManager
    private final Blockchain blockchain;
    private final DatabaseManager dbManager;

    // STATIC: Singleton instance
    private static ElectionManager instance = null;

    // Election state
    private boolean electionOpen;
    private String electionName;
    private String startTime;
    private String endTime;

    // STATIC: tracks total votes cast in this session
    private static int sessionVotes = 0;

    private ElectionManager() {
        this.blockchain = Blockchain.getInstance();
        this.dbManager = DatabaseManager.getInstance();
        this.electionOpen = true;
        this.electionName = "General Election 2026";
        this.startTime = java.time.LocalDateTime.now().toString();
        this.endTime = "TBD";
    }

    public static ElectionManager getInstance() {
        if (instance == null) {
            instance = new ElectionManager();
        }
        return instance;
    }

    /**
     * Admin adds a new candidate to the election.
     *
     * EXCEPTION HANDLING: throws if candidate ID already exists
     */
    public Candidate addCandidate(String id, String name, String party, String symbol, String description) {
        if (dbManager.candidateExists(id)) {
            throw new ElectionException("Candidate with ID '" + id + "' already exists.");
        }
        if (name.trim().isEmpty() || party.trim().isEmpty()) {
            throw new ElectionException("Candidate name and party cannot be empty.");
        }

        Candidate candidate = new Candidate(id, name, party, symbol, description);
        dbManager.saveCandidate(candidate);
        System.out.println("Candidate added: " + candidate);
        return candidate;
    }

    /**
     * METHOD OVERLOADING: Simplified addCandidate without description
     */
    public Candidate addCandidate(String id, String name, String party) {
        return addCandidate(id, name, party, "★", "No description.");
    }

    /**
     * Casts a vote for a candidate.
     * This is the main voting operation — creates a Vote, stores it in blockchain.
     *
     * EXCEPTION HANDLING:
     * - DuplicateVoteException if voter already voted
     * - ElectionException if election is closed or candidate not found
     */
    public Block castVote(Voter voter, String candidateId) {
        // Check if election is open
        if (!electionOpen) {
            throw new ElectionException("The election is currently closed. Voting is not allowed.");
        }

        // EXCEPTION HANDLING: Prevent duplicate voting
        if (voter.isHasVoted()) {
            throw new DuplicateVoteException(voter.getId());
        }

        // Find the candidate
        Candidate candidate = dbManager.getCandidateById(candidateId);
        if (candidate == null) {
            throw new ElectionException("Candidate with ID '" + candidateId + "' not found.");
        }

        if (!candidate.isActive()) {
            throw new ElectionException("Candidate '" + candidate.getName() + "' is not active.");
        }

        // Create the Vote object
        Vote vote = new Vote(voter.getId(), candidateId, candidate.getName());

        // Add vote to blockchain
        Block newBlock = blockchain.addVote(vote);

        // Update voter's status (mark as voted)
        voter.markAsVoted(candidateId);
        dbManager.updateVoter(voter);

        // Increment candidate's vote count
        candidate.incrementVote();
        List<Candidate> allCandidates = dbManager.getAllCandidates();
        for (Candidate c : allCandidates) {
            if (c.getCandidateId().equals(candidateId)) {
                c.setVoteCount(candidate.getVoteCount());
            }
        }
        dbManager.updateAllCandidates(allCandidates);

        // Persist blockchain
        dbManager.saveBlockchain(blockchain);

        // Track session votes
        sessionVotes++;

        System.out.println("Vote cast successfully! Block #" + newBlock.getIndex());
        return newBlock;
    }

    /**
     * Returns a sorted list of candidates by vote count (descending).
     */
    public List<Candidate> getResultsSorted() {
        List<Candidate> candidates = dbManager.getAllCandidates();
        candidates.sort((a, b) -> b.getVoteCount() - a.getVoteCount());
        return candidates;
    }

    /**
     * Returns the winner (candidate with the most votes).
     * Returns null if no candidates or no votes cast.
     */
    public Candidate getWinner() {
        List<Candidate> sorted = getResultsSorted();
        if (sorted.isEmpty() || sorted.get(0).getVoteCount() == 0) return null;
        return sorted.get(0);
    }

    /**
     * Returns total number of votes cast across all candidates.
     */
    public int getTotalVotesCast() {
        int total = 0;
        for (Candidate c : dbManager.getAllCandidates()) {
            total += c.getVoteCount();
        }
        return total;
    }

    /**
     * Validates blockchain integrity.
     */
    public boolean validateBlockchain() {
        return blockchain.isChainValid();
    }

    /**
     * Searches for a voter by ID.
     */
    public Voter searchVoter(String voterId) {
        return dbManager.getVoterById(voterId);
    }

    /**
     * Returns vote history for a specific voter (from blockchain).
     */
    public Vote getVoteHistory(String voterId) {
        return blockchain.findVoteByVoterId(voterId);
    }

    // Getters
    public boolean isElectionOpen()    { return electionOpen; }
    public String getElectionName()    { return electionName; }
    public String getStartTime()       { return startTime; }
    public String getEndTime()         { return endTime; }
    public Blockchain getBlockchain()  { return blockchain; }

    // Setters (Admin controls)
    public void openElection()  { electionOpen = true; endTime = "TBD"; }
    public void closeElection() {
        electionOpen = false;
        endTime = java.time.LocalDateTime.now().toString();
    }
    public void setElectionName(String name) { this.electionName = name; }

    // STATIC
    public static int getSessionVotes()  { return sessionVotes; }
    public static void resetSession()    { sessionVotes = 0; }
}
