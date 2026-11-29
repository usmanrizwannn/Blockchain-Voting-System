package voting.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * HashUtil provides SHA-256 hashing functionality for the blockchain.
 *
 * OOP Concepts Demonstrated:
 * - Static methods (utility class, no need to instantiate)
 * - Exception handling
 */
public class HashUtil {

    // Private constructor: prevents instantiation of utility class
    private HashUtil() {
        throw new UnsupportedOperationException("HashUtil is a utility class and cannot be instantiated.");
    }

    /**
     * Computes SHA-256 hash of a given input string.
     * Returns a 64-character hexadecimal string.
     *
     * EXCEPTION HANDLING: handles NoSuchAlgorithmException (though SHA-256 is always available in Java)
     */
    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));

            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            // EXCEPTION HANDLING: This shouldn't happen with SHA-256 in standard Java
            throw new RuntimeException("SHA-256 algorithm not found! This should never happen.", e);
        } catch (java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("UTF-8 encoding not supported.", e);
        }
    }

    /**
     * Simple mining check: returns true if hash starts with required number of zeros.
     * This simulates Proof-of-Work in a simplified way.
     *
     * @param hash      - the computed hash
     * @param difficulty - number of leading zeros required
     */
    public static boolean meetsTarget(String hash, int difficulty) {
        String target = "0".repeat(difficulty);
        return hash.startsWith(target);
    }

    /**
     * Generates a short display-friendly version of a hash (first 16 chars + "...")
     */
    public static String shortHash(String fullHash) {
        if (fullHash == null || fullHash.length() < 16) return fullHash;
        return fullHash.substring(0, 16) + "...";
    }
}
