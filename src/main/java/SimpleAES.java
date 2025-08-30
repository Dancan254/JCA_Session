import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;

/*
    So here are some of the key steps you will need to do to implement AES encryption.
    1. Key generation - this key will be used to encrypt and decrypt the data.
    2. Plain text preparation - the data to be encrypted
    3. Encryption - use the key + algorithm to encrypt the plain text - text - cipher text
    4. Transmission - if there is need to tranmit it
    5. Decryption - use the key + algorithm to decrypt the cipher text - cipher text - text
 */
public class SimpleAES {
    public static void main(String[] args) {
        String message = "I love Java";
        System.out.println("Original message: " + message);
        SecretKey secretKey = generateSecretKey();
        String encryptedMessage = encrypt(message, secretKey);
        System.out.println("Encrypted message: " + encryptedMessage);
        String decryptedMessage = decrypt(encryptedMessage, secretKey);
        System.out.println("Decrypted Message: " + decryptedMessage);
    }

    private static SecretKey generateSecretKey(){
        try{
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(256);
            return keyGenerator.generateKey();
        }catch (NoSuchAlgorithmException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return null;
        }
    }

    private static String encrypt(String message, SecretKey secretKey){
        try{
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] encryptedBytes = cipher.doFinal(message.getBytes());
            String encryptedMessage = Base64.getEncoder().encodeToString(encryptedBytes);
            return encryptedMessage;
        }catch (NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException | InvalidKeyException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return "An exception occurred:";
        }
    }

    private static String decrypt(String encryptedMessage, SecretKey secretKey){
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = cipher.doFinal(Base64.getDecoder().decode(encryptedMessage));
            return new String(decoded, UTF_8);
        }catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException |
                BadPaddingException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return "An exception occurred:";
        }

    }
    //encrypt using best practices, some padding, initialization vector
    private static String encrypt2(String message, SecretKey secretKey){
        try {
            byte[] iv = new byte[16];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);

            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKSC5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);
            byte[] cipherText = cipher.doFinal(message.getBytes());
            //combine iv and cipher text
            byte[] ivAndCipherText = new byte[iv.length+cipherText.length];
            System.arraycopy(iv, 0, ivAndCipherText, 0, iv.length);
            System.arraycopy(cipherText, 0, ivAndCipherText, iv.length, cipherText.length);
            return Base64.getEncoder().encodeToString(ivAndCipherText);
        }catch (NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException |
                InvalidKeyException | InvalidAlgorithmParameterException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return "An exception occurred:";
        }
    }
}
