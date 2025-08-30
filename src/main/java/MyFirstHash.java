import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

public class MyFirstHash {
    public static void main(String[] args) {

        try {
            //choose the hash algorithm
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");

            //the text we wish to hash
            String text = "Hi we";
            System.out.println("text: " + Arrays.toString(text.getBytes()));
            //let's now create the hash, remember to specify the standard used for the hash
            //the input data is converted into byte form - hashing algos operate binary data(bytes)

            byte[] hashBytes = hasher.digest(text.getBytes(StandardCharsets.UTF_8));

            //now we convert it into a readable format
            String hashString = bytesToHex(hashBytes);

            System.out.println("Byte representation:\n"+ Arrays.toString(hashBytes)); // the array representation of the hash
            System.out.println("Original text: " + text);
            System.out.println("Hash: " + hashString);
        } catch (Exception e) {
            System.err.println("Oooops!!! something went wrong\n"+ e.getMessage());
        }
    }

    /*
     - iterate through the byte array
     - convert each byte to hex value -> normally two hex digits per byte
     - concatenate the hex values into a single string
     */
    public static String bytesToHex(byte[] hashBytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            // %02x -> x-specifier for hex values-> 02 -> 2 digits
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }
}
