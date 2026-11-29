package voting.blockchain;

import voting.model.Vote;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Blockchain manages the linked list of blocks.
 * Each block is cryptographically linked to the previous one.
 *
 * OOP Concepts Demonstrated:
 * - Encapsulation (chain is private, accessed through methods)
 * - Composition (Blockchain has-a list of Blocks)
 * - ArrayLists
 * - Exception handling
 * - Static members
 */
public class Blockchain {

    // ENCAPSULATION: private chain
    private final List<Block> chain;        // COMPOSITION: has-a list of Block objects

    // STATIC: Timestamp formatter shared across all instances
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // STATIC: Single instance (Singleton pattern - basic version)
    private static Blockchain instance = null;

    /**
     * Private constructor to control instantiation (Singleton)
     */
    private Blockchain() {
        this.chain = new ArrayList<>();
        createGenesisBlock();   // Every blockchain starts with a genesis block
    }

    /**
     * STATIC METHOD: Returns the single instance of Blockchain
     */
    public static Blockchain getInstance() {
        if (instance == null) {
            instance = new Blockchain();
        }
        return instance;
    }

    /**
     * Resets instance (useful for testing/reloading from file)
     */
    public static void resetInstance() {
        instance = null;
    }

    /**
     * Creates the very first block in the chain (genesis block).
     * The genesis block has no previous hash ("0000...").
     */
    private void createGenesisBlock() {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        Block genesis = new Block(0, timestamp, "0000000000000000");
        chain.add(genesis);
        System.out.println("Genesis block created.");
    }

    /**
     * Adds a new vote as a block to the blockchain.
     * Returns the newly created block.
     *
     * EXCEPTION HANDLING: throws if vote is null
     */
    public Block addVote(Vote vote) {
        if (vote == null) {
            // EXCEPTION HANDLING: Custom exception
            throw new IllegalArgumentException("Vote cannot be null!");
        }

        String timestamp = LocalDateTime.now().format(FORMATTER);
        Block previous = getLatestBlock();
        Block newBlock = new Block(chain.size(), timestamp, vote, previous.getCurrentHash());
        chain.add(newBlock);
        return newBlock;
    }

    /**
     * Returns the latest block in the chain.
     */
    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    /**
     * Validates the entire blockchain for integrity.
     * Checks:
     *   1. Each block's stored hash matches its recalculated hash.
     *   2. Each block's previousHash matches the actual previous block's hash.
     *
     * Returns true if the chain is unmodified and valid.
     */
    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i - 1);

            // Check 1: Block's own hash integrity
            if (!current.getCurrentHash().equals(current.calculateHash())) {
                System.out.println("⚠ Tampered block detected at index: " + i);
                return false;
            }

            // Check 2: Link integrity (chain connection)
            if (!current.getPreviousHash().equals(previous.getCurrentHash())) {
                System.out.println("⚠ Broken chain link between block " + (i-1) + " and " + i);
                return false;
            }
        }
        return true;
    }

    /**
     * Returns all votes stored in the blockchain (skips genesis block).
     */
    public List<Vote> getAllVotes() {
        List<Vote> votes = new ArrayList<>();
        for (int i = 1; i < chain.size(); i++) {       // start from 1 to skip genesis
            Vote v = chain.get(i).getVote();
            if (v != null) {
                votes.add(v);
            }
        }
        return votes;
    }

    /**
     * Returns all blocks including genesis.
     */
    public List<Block> getChain() {
        return new ArrayList<>(chain);      // Returns a copy for safety (defensive copy)
    }

    /**
     * Total number of blocks (including genesis)
     */
    public int size() {
        return chain.size();
    }

    /**
     * Total number of vote blocks (excluding genesis)
     */
    public int getTotalVotes() {
        return chain.size() - 1;
    }

    /**
     * Finds a vote by voter ID in the blockchain
     */
    public Vote findVoteByVoterId(String voterId) {
        for (Block block : chain) {
            if (block.getVote() != null && block.getVote().getVoterId().equals(voterId)) {
                return block.getVote();
            }
        }
        return null;    // not found
    }

    /**
     * Loads blocks from a list (used when restoring from file)
     */
    public void loadChain(List<Block> blocks) {
        chain.clear();
        chain.addAll(blocks);
        System.out.println("Blockchain loaded with " + chain.size() + " blocks.");
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== BLOCKCHAIN (").append(chain.size()).append(" blocks) ===\n");
        for (Block b : chain) {
            sb.append(b.toString()).append("\n");
        }
        sb.append("=== VALIDITY: ").append(isChainValid() ? "✔ VALID" : "✘ INVALID").append(" ===");
        return sb.toString();
    }
}
