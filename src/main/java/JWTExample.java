import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.time.Instant;

public class JWTExample {
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    public static void main(String[] args) throws Exception {
        String secret = "mySecretKey123456789"; // Should be much longer in production
        String username = "john_doe";
        long expirationTime = Instant.now().getEpochSecond() + 3600; // 1 hour

        // Create JWT token
        String token = createJWT(username, expirationTime, secret);
        System.out.println("Generated JWT: " + token);

        // Validate JWT token
        boolean isValid = validateJWT(token, secret);
        System.out.println("Token is valid: " + isValid);

        // Parse JWT payload
        JWTPayload payload = parseJWT(token);
        if (payload != null) {
            System.out.println("Username: " + payload.username);
            System.out.println("Expires at: " + Instant.ofEpochSecond(payload.exp));
            System.out.println("Is expired: " + (payload.exp < Instant.now().getEpochSecond()));
        }

        // Test with tampered token
        String tamperedToken = token.substring(0, token.length() - 5) + "XXXXX";
        boolean isTamperedValid = validateJWT(tamperedToken, secret);
        System.out.println("Tampered token is valid: " + isTamperedValid);
    }

    public static String createJWT(String username, long expirationTime, String secret) throws Exception {
        // JWT Header
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String encodedHeader = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(header.getBytes(StandardCharsets.UTF_8));

        // JWT Payload
        String payload = String.format("{\"username:\"%s\",\"exp\":%d}", username, expirationTime);
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));

        // Create signature
        String data = encodedHeader + "." + encodedPayload;
        String signature = createHMACSignature(data, secret);

        return data + "." + signature;
    }

    public static boolean validateJWT(String token, String secret) throws Exception {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return false;
        }

        String data = parts[0] + "." + parts[1];
        String signature = parts[2];

        String expectedSignature = createHMACSignature(data, secret);
        return signature.equals(expectedSignature);
    }

    public static JWTPayload parseJWT(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            String payloadJson = new String(payloadBytes, StandardCharsets.UTF_8);

            // Simple JSON parsing (in production, use proper JSON library)
            String username = extractJsonValue(payloadJson, "username");
            long exp = Long.parseLong(extractJsonValue(payloadJson, "exp"));

            return new JWTPayload(username, exp);
        } catch (Exception e) {
            return null;
        }
    }

    private static String createHMACSignature(String data, String secret) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(secretKey);
        byte[] signature = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
    }

    private static String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\":\"?([^,}\"]+)\"?";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    static class JWTPayload {
        final String username;
        final long exp;

        JWTPayload(String username, long exp) {
            this.username = username;
            this.exp = exp;
        }
    }
}