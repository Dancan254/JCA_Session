/*
Never store passwords in plain text.
Use a hashing algorithm to convert the password to a hashed value with a Key Derivation Function (KDF).
Steps:
A hashing algorithm
Add a salt(16-byte) - random value added to the password before hashing to prevent dictionary attacks, rainbow table attacks, etc.
you can hash the password multiple times to increase the security of the password.
Store the hashed password and the salt in the database.
 */

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class PasswordStorage {

    record PasswordInfo(byte[] salt, byte[] hash){}

    public static void main(String[] args) {
        String password = "MyPassWord123";
        PasswordInfo passwordInfo = generatePasswordInfo(password);
        System.out.println("Password stored successfully");
        System.out.println("======".repeat(10));
        System.out.println("Salt: " + MyFirstHash.bytesToHex(passwordInfo.salt));
        System.out.println("Hash: " + MyFirstHash.bytesToHex(passwordInfo.hash));

        // now let's verify the password
        System.out.println("\nTesting password Verification");
        System.out.println("======".repeat(10));
        boolean verified = verifyPassword(password, passwordInfo);
        System.out.println("Correct password?: " + verified);
        //wrong password
        String wrongPassword = "Wrong password";
        verified = verifyPassword(wrongPassword, passwordInfo);
        System.out.println("Correct password?: " + verified);

        //different salts produce different hashes
        PasswordInfo passwordInfo2 = generatePasswordInfo(password);
        System.out.println("Same password but different salt:");
        System.out.println("Hash 1: " + MyFirstHash.bytesToHex(passwordInfo.hash));
        System.out.println("Hash 2: " + MyFirstHash.bytesToHex(passwordInfo2.hash));
        System.out.println("Are hashes same?: " + Arrays.equals(passwordInfo.hash, passwordInfo2.hash));
    }
    private static boolean verifyPassword(String password, PasswordInfo passwordInfo) {
        try{
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");
            hasher.update(passwordInfo.salt);
            byte[] hashBytes = hasher.digest(password.getBytes(StandardCharsets.UTF_8));
            return Arrays.equals(hashBytes, passwordInfo.hash);
        }catch (NoSuchAlgorithmException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return false;
        }
    }
    private static PasswordInfo generatePasswordInfo(String password) {
        try {
            //generate salt
            byte[] salt = generateSalt();
            // now let's hash the password
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");
            //update the hasher with the salt
            hasher.update(salt);
            byte[] hashBytes = hasher.digest(password.getBytes(StandardCharsets.UTF_8));
            return new PasswordInfo(salt, hashBytes);
        }catch (NoSuchAlgorithmException e){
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

}
