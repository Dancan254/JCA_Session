import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

public class PasswordUtils {
    // this I did to demo password hashing using the PBKDF2 algorithm
    // I also used a salt and iterations to increase the security of the password.
    private static final int ITERATIONS = 10000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    public static void main(String[] args) {

        try{
            String password = "123abcD";
            String salt = Base64.getEncoder().encodeToString(generateSalt());
            String hashedPassword = hashPassword(password, salt);
            System.out.println("Password: " + password);
            System.out.println("Salt: " + salt);
            System.out.println("Hashed Password: " + hashedPassword);

            boolean isMatch = verifyPassword(password, salt, hashedPassword);
            System.out.println("Password matches?: " + isMatch);
        }catch (Exception e){
            System.err.println("Oops!!! something went wrong\n"+ e.getMessage());
        }
    }

    public static byte[] generateSalt(){
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }
    public static String hashPassword(String password, String salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] saltBytes = salt.getBytes();
        //create the PBKDF key spec
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, HASH_LENGTH);
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(ALGORITHM);
        byte[] hash = keyFactory.generateSecret(spec).getEncoded();
        return Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(String password, String salt, String hash) throws NoSuchAlgorithmException, InvalidKeySpecException {
        String hashedPassword = hashPassword(password, salt);
        return hashedPassword.equals(hash);
    }
}
