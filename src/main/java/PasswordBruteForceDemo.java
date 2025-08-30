import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;

public class PasswordBruteForceDemo {

    record PasswordInfo(byte[] salt, byte[] hash){}

    // Character sets for brute force
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()_+-=[]{}|;:,. <>?";

    // Combined character set
    private static final String ALL_CHARS = LOWERCASE + UPPERCASE + DIGITS + SPECIAL;

    private static long attemptCount = 0;

    public static void main(String[] args) {
        // Test password - using a simple one for demonstration
        String targetPassword = "abc "; // Simple password for demo

        System.out.println("=== Password Brute Force Demonstration ===");
        System.out.println("Target password: " + targetPassword);
        System.out.println("Character set size: " + ALL_CHARS.length());

        // Generate password info for the target
        PasswordInfo targetInfo = generatePasswordInfo(targetPassword);
        System.out.println("Salt: " + bytesToHex(targetInfo.salt));
        System.out.println("Hash: " + bytesToHex(targetInfo.hash));

        System.out.println("\n=== Starting Brute Force Attack ===");
        long startTime = System.currentTimeMillis();

        // Try different approaches
        System.out.println("Trying dictionary attack first...");
        if (dictionaryAttack(targetInfo)) {
            printResults(startTime);
            return;
        }

        System.out.println("Dictionary attack failed. Starting brute force...");

        // Brute force with increasing length
        for (int length = 1; length <= 6; length++) {
            System.out.println("Trying passwords of length: " + length);
            if (bruteForceLength(targetInfo, length)) {
                printResults(startTime);
                return;
            }

            // Show progress every million attempts
            if (attemptCount % 1000000 == 0) {
                long elapsed = System.currentTimeMillis() - startTime;
                System.out.printf("Attempts so far: %,d (Time: %.2f seconds)%n",
                        attemptCount, elapsed / 1000.0);
            }
        }

        System.out.println("Password not found within reasonable time limit.");
        printResults(startTime);
    }

    private static boolean dictionaryAttack(PasswordInfo targetInfo) {
        // Common passwords to try first
        String[] commonPasswords = {
                "password", "123456", "password123", "admin", "qwerty",
                "letmein", "welcome", "monkey", "dragon", "abc123",
                "abc", "test", "user", "guest", "pass"
        };

        for (String password : commonPasswords) {
            attemptCount++;
            if (verifyPassword(password, targetInfo)) {
                System.out.println("Password found with dictionary attack: " + password);
                return true;
            }
        }
        return false;
    }

    private static boolean bruteForceLength(PasswordInfo targetInfo, int length) {
        return bruteForceRecursive(targetInfo, "", length);
    }

    private static boolean bruteForceRecursive(PasswordInfo targetInfo, String current, int remaining) {
        if (remaining == 0) {
            attemptCount++;

            // Show progress every 10000 attempts for shorter passwords
            if (attemptCount % 10000 == 0) {
                System.out.printf("Attempt %,d: %s%n", attemptCount, current);
            }

            if (verifyPassword(current, targetInfo)) {
                System.out.println("PASSWORD FOUND: " + current);
                return true;
            }
            return false;
        }

        for (char c : ALL_CHARS.toCharArray()) {
            if (bruteForceRecursive(targetInfo, current + c, remaining - 1)) {
                return true;
            }

            // Timeout after reasonable number of attempts to prevent infinite running
            if (attemptCount > 10000000) { // 10 million attempts
                System.out.println("Stopping after 10 million attempts for demonstration purposes.");
                return false;
            }
        }
        return false;
    }

    private static void printResults(long startTime) {
        long endTime = System.currentTimeMillis();
        double elapsedSeconds = (endTime - startTime) / 1000.0;

        System.out.println("\n=== Brute Force Results ===");
        System.out.printf("Total attempts: %,d%n", attemptCount);
        System.out.printf("Time elapsed: %.2f seconds%n", elapsedSeconds);
        System.out.printf("Attempts per second: %,.0f%n", attemptCount / elapsedSeconds);

        // Calculate theoretical time for longer passwords
        System.out.println("\n=== Security Analysis ===");
        for (int len = 4; len <= 12; len++) {
            long combinations = (long) Math.pow(ALL_CHARS.length(), len);
            double avgTime = combinations / 2.0 / (attemptCount / elapsedSeconds);
            System.out.printf("Length %d: %,d combinations, avg time to crack: %s%n",
                    len, combinations, formatTime(avgTime));
        }
    }

    private static String formatTime(double seconds) {
        if (seconds < 60) return String.format("%.1f seconds", seconds);
        if (seconds < 3600) return String.format("%.1f minutes", seconds / 60);
        if (seconds < 86400) return String.format("%.1f hours", seconds / 3600);
        if (seconds < 31536000) return String.format("%.1f days", seconds / 86400);
        return String.format("%.1f years", seconds / 31536000);
    }

    // Password verification method (same as original)
    private static boolean verifyPassword(String password, PasswordInfo passwordInfo) {
        try {
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");
            hasher.update(passwordInfo.salt);
            byte[] hashBytes = hasher.digest(password.getBytes(StandardCharsets.UTF_8));
            return Arrays.equals(hashBytes, passwordInfo.hash);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("No such algorithm: " + e.getMessage());
            return false;
        }
    }

    // Password info generation (same as original)
    private static PasswordInfo generatePasswordInfo(String password) {
        try {
            byte[] salt = generateSalt();
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");
            hasher.update(salt);
            byte[] hashBytes = hasher.digest(password.getBytes(StandardCharsets.UTF_8));
            return new PasswordInfo(salt, hashBytes);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("No such algorithm: " + e.getMessage());
            return new PasswordInfo(new byte[0], new byte[0]);
        }
    }

    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    // Utility method to convert bytes to hex
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
