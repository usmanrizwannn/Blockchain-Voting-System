package voting.blockchain;

import voting.util.HashUtil;
import voting.model.Vote;

/**
 * Block represents one unit in the blockchain.
 * Each block stores a vote and is cryptographically linked to the previous block.
 *
 * OOP Concepts Demonstrated:
 * - Encapsulation (all fields private)
 * - Composition (Block has-a Vote)
 * - Constructor overloading
 * - Static members (DIFFICULTY)
 */
public class Block {

    // ENCAPSULATION: Private fields
    private int index;              // Position of this block in the chain
    private String timestamp;       // When this block was created
    private Vote vote;              // COMPOSITION: Block has-a Vote
    private String data;            // String version of vote data (stored in hash)
    private String previousHash;    // Hash of the previous block (linking mechanism)
    private String currentHash;     // This block's own hash
    private int nonce;              // Number used for mining

    // STATIC: Mining difficulty (2 = hash must start with "00")
    public static final int DIFFICULTY = 2;

    /**
     * CONSTRUCTOR: Creates a new block with a vote.
     * Mining happens automatically upon creation.
     */
    public Block(int index, String timestamp, Vote vote, String previousHash) {
        this.index = index;
        this.timestamp = timestamp;
        this.vote = vote;
        this.data = (vote != null) ? vote.toBlockData() : "GENESIS BLOCK";
        this.previousHash = previousHash;
        this.nonce = 0;
        this.currentHash = mineBlock();     // Mine the block on creation
    }

    /**
     * CONSTRUCTOR OVERLOADING: Genesis block constructor (no vote)
     */
    public Block(int index, String timestamp, String previousHash) {
        this(index, timestamp, null, previousHash);
    }

    /**
     * CONSTRUCTOR OVERLOADING: Full reconstruction constructor (for loading from file)
     */
    public Block(int index, String timestamp, Vote vote, String data,
                 String previousHash, String currentHash, int nonce) {
        this.index = index;
        this.timestamp = timestamp;
        this.vote = vote;
        this.data = data;
        this.previousHash = previousHash;
        this.currentHash = currentHash;
        this.nonce = nonce;
        // Note: we don't re-mine, just restore the stored values
    }

    /**
     * Calculates this block's hash based on its contents.
     * Any change to the block data will produce a completely different hash.
     */
    public String calculateHash() {
        return HashUtil.sha256(index + timestamp + data + previousHash + nonce);
    }

    /**
     * Simple Proof-of-Work mining:
     * Keeps incrementing nonce until hash starts with required zeros.
     *
     * EXCEPTION HANDLING is inside HashUtil.sha256
     */
    private String mineBlock() {
        String target = "0".repeat(DIFFICULTY);
        String hash = calculateHash();

        while (!hash.startsWith(target)) {
            nonce++;
            hash = calculateHash();
        }

        System.out.println("Block #" + index + " mined! Nonce: " + nonce + " | Hash: " + HashUtil.shortHash(hash));
        return hash;
    }

    /**
     * Verifies block integrity: recalculates hash and checks it matches stored hash.
     */
    public boolean isValid() {
        return currentHash.equals(calculateHash());
    }

    // ENCAPSULATION: Getters only (blocks are immutable after creation)
    public int getIndex()          { return index; }
    public String getTimestamp()   { return timestamp; }
    public Vote getVote()          { return vote; }
    public String getData()        { return data; }
    public String getPreviousHash(){ return previousHash; }
    public String getCurrentHash() { return currentHash; }
    public int getNonce()          { return nonce; }

    @Override
    public String toString() {
        return String.format(
            "Block #%d | Time: %s | Hash: %s | PrevHash: %s | Nonce: %d",
            index, timestamp,
            HashUtil.shortHash(currentHash),
            HashUtil.shortHash(previousHash),
            nonce
        );
    }

    /**
     * Multi-line display for the blockchain viewer panel
     */
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("┌─────────────────────────────────────────────────────────────┐\n");
        sb.append(String.format("│ Block #%-55d │\n", index));
        sb.append("├─────────────────────────────────────────────────────────────┤\n");
        sb.append(String.format("│ Time     : %-49s │\n", timestamp));
        sb.append(String.format("│ Data     : %-49s │\n", truncate(data, 49)));
        sb.append(String.format("│ Nonce    : %-49d │\n", nonce));
        sb.append(String.format("│ PrevHash : %-49s │\n", truncate(previousHash, 49)));
        sb.append(String.format("│ CurrHash : %-49s │\n", truncate(currentHash, 49)));
        sb.append("└─────────────────────────────────────────────────────────────┘");
        return sb.toString();
    }

    private String truncate(String s, int max) {
        if (s == null) return "null";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    /**
     * CSV format for file-based persistence
     * Format: index|timestamp|data|previousHash|currentHash|nonce|voteId|voterId|candidateId|candidateName|voteTimestamp
     */
    public String toCsv() {
        String votePart = (vote != null) ? vote.toCsv() : "NULL,NULL,NULL,NULL,NULL";
        return String.join("|",
            String.valueOf(index),
            timestamp,
            data,
            previousHash,
            currentHash,
            String.valueOf(nonce),
            votePart
        );
    }

    /**
     * STATIC FACTORY: Reconstruct Block from CSV line
     */
    public static Block fromCsv(String csvLine) {
        String[] parts = csvLine.split("\\|", -1);
        if (parts.length < 7) return null;

        int idx = Integer.parseInt(parts[0]);
        String ts = parts[1];
        String data = parts[2];
        String prevHash = parts[3];
        String currHash = parts[4];
        int nonce = Integer.parseInt(parts[5]);
        String voteData = parts[6];

        Vote v = null;
        if (!voteData.startsWith("NULL")) {
            v = Vote.fromCsv(voteData);
        }

        return new Block(idx, ts, v, data, prevHash, currHash, nonce);
    }
}
