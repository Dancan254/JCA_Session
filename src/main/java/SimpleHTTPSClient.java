/*
 1. Browser → Server: "Hello, let's talk securely"
2. Server → Browser: "Here's my certificate and public key"
3. Browser: Verifies certificate, generates session key
4. Browser → Server: Session key encrypted with server's public key
5. Both sides: Use session key for fast symmetric encryption
 */

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.util.Optional;

public class SimpleHTTPSClient {
    public static void main(String[] args) {
        try {
            // Step 1: Make an HTTPS connection
            URL url = new URL("https://www.google.com");
            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();

            // Step 2: Show SSL/TLS information
            showSSLInfo(connection);

            // Step 3: Read the response
            System.out.println("\nResponse from server:");
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showSSLInfo(HttpsURLConnection connection) throws Exception{
        //connect to the ssl info
        connection.connect();

        //get the ssl info
        Optional<SSLSession> session = connection.getSSLSession();

        System.out.println("🔒 SSL/TLS Information:");
        System.out.println("Protocol: " + session.get().getProtocol());
        System.out.println("Cipher Suite: " + session.get().getCipherSuite());
        System.out.println("Local Principal: " + session.get().getLocalPrincipal());
        System.out.println("Peer Principal: " + session.get().getPeerPrincipal());
        System.out.println("Peer Host: " + session.get().getPeerHost());

        //server certificates
        X509Certificate[] certificates = (X509Certificate[]) session.get().getPeerCertificates();
        X509Certificate serverCertificate = certificates[0];
        System.out.println("Server Certificate: ");
        System.out.println("Subject: " + serverCertificate.getSubjectDN());
        System.out.println("Issuer: " + serverCertificate.getIssuerDN());
        System.out.println("Valid From: " + serverCertificate.getNotBefore());
        System.out.println("Valid To: " + serverCertificate.getNotAfter());
        System.out.println("Serial Number: " + serverCertificate.getSerialNumber());

        //show algo
        System.out.println("Key algorithm: " + serverCertificate.getPublicKey().getAlgorithm());

    }
}
