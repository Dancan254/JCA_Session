import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.*;
import java.nio.file.*;
import java.security.SecureRandom;

public class ImageEncryption {
    public static void main(String[] args) {
        try {
            // Step 1: Generate encryption key
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            SecretKey key = keyGen.generateKey();

            // Step 2: Read image file
            String originalImage = "images/akiba.png";  // Put your image here
            String encryptedImage = "images/encrypted/photo.encrypted";
            String decryptedImage = "images/decrypted/photo_decrypted.jpg";

            System.out.println("🖼️ Starting image encryption demo...");

            // Step 3: Encrypt the image
            encryptFile(originalImage, encryptedImage, key);
            System.out.println("✅ Image encrypted successfully!");

            // Step 4: Decrypt the image
            decryptFile(encryptedImage, decryptedImage, key);
            System.out.println("✅ Image decrypted successfully!");

            // Step 5: Show file sizes
            showFileInfo(originalImage, encryptedImage, decryptedImage);

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    public static void encryptFile(String inputFile, String outputFile, SecretKey key) throws Exception {
        // Read the entire file
        byte[] fileData = Files.readAllBytes(Paths.get(inputFile));

        // Setup encryption
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);

        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        // Encrypt the file data
        byte[] encryptedData = cipher.doFinal(fileData);

        // Write IV + encrypted data to file
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(iv);  // Write IV first
            fos.write(encryptedData);  // Then encrypted data
        }
    }

    public static void decryptFile(String inputFile, String outputFile, SecretKey key) throws Exception {
        // Read the encrypted file
        byte[] fileData = Files.readAllBytes(Paths.get(inputFile));

        // Extract IV (first 12 bytes)
        byte[] iv = new byte[12];
        System.arraycopy(fileData, 0, iv, 0, 12);

        // Extract encrypted data (rest of the file)
        byte[] encryptedData = new byte[fileData.length - 12];
        System.arraycopy(fileData, 12, encryptedData, 0, encryptedData.length);

        // Setup decryption
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        // Decrypt the data
        byte[] decryptedData = cipher.doFinal(encryptedData);

        // Write decrypted data to file
        Files.write(Paths.get(outputFile), decryptedData);
    }

    private static void showFileInfo(String original, String encrypted, String decrypted) throws Exception {
        System.out.println("\n📊 File Information:");
        System.out.println("Original:  " + Files.size(Paths.get(original)) + " bytes");
        System.out.println("Encrypted: " + Files.size(Paths.get(encrypted)) + " bytes");
        Path path1 = Paths.get(decrypted);
        System.out.println("Decrypted: " + Files.size(Paths.get(decrypted)) + " bytes");

        // Verify files are identical
        byte[] originalBytes = Files.readAllBytes(Paths.get(original));
        byte[] decryptedBytes = Files.readAllBytes(Paths.get(decrypted));

        boolean identical = java.util.Arrays.equals(originalBytes, decryptedBytes);
        System.out.println("Files match: " + (identical ? "✅ YES" : "❌ NO"));
    }
}