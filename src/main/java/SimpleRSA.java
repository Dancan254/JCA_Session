import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.*;
import java.util.Base64;

/*
    here we are implementing Asymmetric Encryption using RSA
    Key steps:
    1. Generate the Key Pair
    2. Encrypt the data using the public key
    3. Decrypt the data using the private key
    Key Size: Use at least 2048 bits for RSA keys to ensure security.
Padding: The default padding scheme is RSA/ECB/PKCS1Padding.
For better security, consider using OAEP padding (RSA/ECB/OAEPWithSHA-256AndMGF1Padding).
Performance: RSA is computationally expensive.
For large data, encrypt a symmetric key (e.g., AES key) with RSA and use the symmetric key for the actual data encryption.
 */
public class SimpleRSA {
    public static void main(String[] args) {

        String text = "I love Java";
        System.out.println("Original message: " + text);

        KeyPair keyPair = generateKeyPair();
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        String encryptedMessage = encrypt(text, publicKey);
        System.out.println("Encrypted message: " + encryptedMessage);

        String decryptedMessage = decrypt(encryptedMessage, privateKey);
        System.out.println("Decrypted Message: " + decryptedMessage);
    }

    public static KeyPair generateKeyPair(){
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            return keyGen.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    public static String encrypt(String text, PublicKey publicKey){
        try{
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedText = cipher.doFinal(text.getBytes());
            return Base64.getEncoder().encodeToString(encryptedText);
        }catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException |
                BadPaddingException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return "An exception occurred:";
        }
    }

    public static String decrypt(String encryptedText, PrivateKey privateKey){
        try{
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] decoded = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decoded);
        }catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException |
                BadPaddingException e){
            System.err.println("No such algorithm: " + e.getMessage());
            return "An exception occurred:";
        }
    }
}
