import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.io.*;
import java.nio.file.*;
import java.util.Base64;
import java.time.LocalDateTime;

public class SecureFileSharing {

    public static void main(String[] args) {
        try {
            System.out.println("🔒 Secure File Sharing Service Demo");
            System.out.println("=====================================");

            // Step 1: Setup user keys
            UserKeys alice = new UserKeys("Alice");
            UserKeys bob = new UserKeys("Bob");

            System.out.println("👥 Created user keys for Alice and Bob");

            // Step 2: Alice shares a file with Bob
            String fileName = "secret-document.txt";
            String fileContent = "This is Alice's confidential document!\nIt contains sensitive business information.";

            // Create the file
            Files.write(Paths.get(fileName), fileContent.getBytes());
            System.out.println("📄 Created file: " + fileName);

            // Step 3: Alice encrypts and signs the file for Bob
            SecureFile secureFile = alice.encryptFileFor(fileName, bob.getPublicKey());
            System.out.println("🔐 Alice encrypted file for Bob");

            // Step 4: Bob receives and decrypts the file
            String decryptedContent = bob.decryptFile(secureFile, alice.getPublicKey());
            System.out.println("✅ Bob successfully decrypted the file");

            System.out.println("\n📋 Results:");
            System.out.println("Original content: " + fileContent);
            System.out.println("Decrypted content: " + decryptedContent);
            System.out.println("Content matches: " + fileContent.equals(decryptedContent));

            // Step 5: Show what happens with tampering
            demonstrateTamperingDetection(alice, bob);

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static class UserKeys {
        private final String name;
        private final KeyPair keyPair;

        public UserKeys(String name) throws Exception {
            this.name = name;

            // Generate RSA key pair for this user
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            this.keyPair = keyGen.generateKeyPair();
        }

        public PublicKey getPublicKey() {
            return keyPair.getPublic();
        }

        private PrivateKey getPrivateKey() {
            return keyPair.getPrivate();
        }

        // Encrypt a file for another user
        public SecureFile encryptFileFor(String fileName, PublicKey recipientPublicKey) throws Exception {
            // Step 1: Read the file
            byte[] fileData = Files.readAllBytes(Paths.get(fileName));

            // Step 2: Generate random AES key for file encryption
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            SecretKey aesKey = keyGen.generateKey();

            // Step 3: Encrypt file with AES (fast for large files)
            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);

            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(128, iv));
            byte[] encryptedData = aesCipher.doFinal(fileData);

            // Step 4: Encrypt AES key with recipient's RSA public key
            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsaCipher.init(Cipher.ENCRYPT_MODE, recipientPublicKey);
            byte[] encryptedAESKey = rsaCipher.doFinal(aesKey.getEncoded());

            // Step 5: Sign the encrypted data for authenticity
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(getPrivateKey());
            signature.update(encryptedData);
            byte[] digitalSignature = signature.sign();

            // Step 6: Create secure file package
            return new SecureFile(
                    fileName,
                    encryptedData,
                    iv,
                    encryptedAESKey,
                    digitalSignature,
                    name,
                    LocalDateTime.now().toString()
            );
        }

        // Decrypt a file from another user
        public String decryptFile(SecureFile secureFile, PublicKey senderPublicKey) throws Exception {
            // Step 1: Verify digital signature
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(senderPublicKey);
            signature.update(secureFile.encryptedData);

            if (!signature.verify(secureFile.digitalSignature)) {
                throw new SecurityException("Digital signature verification failed! File may be tampered.");
            }

            // Step 2: Decrypt AES key with our private key
            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            rsaCipher.init(Cipher.DECRYPT_MODE, getPrivateKey());
            byte[] aesKeyBytes = rsaCipher.doFinal(secureFile.encryptedAESKey);
            SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

            // Step 3: Decrypt file data with AES key
            Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
            aesCipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(128, secureFile.iv));
            byte[] decryptedData = aesCipher.doFinal(secureFile.encryptedData);

            return new String(decryptedData);
        }
    }

    static class SecureFile {
        final String fileName;
        final byte[] encryptedData;
        final byte[] iv;
        final byte[] encryptedAESKey;
        final byte[] digitalSignature;
        final String senderName;
        final String timestamp;

        public SecureFile(String fileName, byte[] encryptedData, byte[] iv,
                          byte[] encryptedAESKey, byte[] digitalSignature,
                          String senderName, String timestamp) {
            this.fileName = fileName;
            this.encryptedData = encryptedData;
            this.iv = iv;
            this.encryptedAESKey = encryptedAESKey;
            this.digitalSignature = digitalSignature;
            this.senderName = senderName;
            this.timestamp = timestamp;
        }
    }

    private static void demonstrateTamperingDetection(UserKeys alice, UserKeys bob) throws Exception {
        System.out.println("\n🕵️ Demonstrating Tampering Detection:");

        // Create a file
        String fileName = "important.txt";
        Files.write(Paths.get(fileName), "Important contract details".getBytes());

        // Alice encrypts it
        SecureFile original = alice.encryptFileFor(fileName, bob.getPublicKey());

        // Simulate tampering (change one byte)
        byte[] tamperedData = original.encryptedData.clone();
        tamperedData[0] = (byte) (tamperedData[0] ^ 1); // Flip one bit

        SecureFile tampered = new SecureFile(
                original.fileName, tamperedData, original.iv,
                original.encryptedAESKey, original.digitalSignature,
                original.senderName, original.timestamp
        );

        // Bob tries to decrypt tampered file
        try {
            bob.decryptFile(tampered, alice.getPublicKey());
            System.out.println("❌ SECURITY BREACH: Tampered file was accepted!");
        } catch (SecurityException e) {
            System.out.println("✅ SECURITY WORKING: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✅ SECURITY WORKING: Tampered file rejected");
        }
    }
}