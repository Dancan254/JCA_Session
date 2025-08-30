import javax.net.ssl.*;
import java.security.cert.X509Certificate;
import java.io.*;
import java.net.URL;
import java.util.Optional;

public class SSL_TLS_Demo {
    public static void main(String[] args) {
        System.out.println("🌐 SSL/TLS in Action - Live Demo");
        System.out.println("=================================");

        // Test multiple real websites
        String[] testSites = {
                "https://www.google.com",
                "https://github.com",
                "https://stackoverflow.com",
                "https://httpbin.org/json"
        };

        for (String site : testSites) {
            System.out.println("\n🔍 Analyzing: " + site);
            analyzeSSLSite(site);
        }

        // Demonstrate the difference
        demonstrateHTTPvsHTTPS();
    }

    private static void analyzeSSLSite(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.connect();

            SSLSession session = connection.getSSLSession().get();
            X509Certificate[] certs = (X509Certificate[]) session.getPeerCertificates();

            System.out.println("  🔒 Protocol: " + session.getProtocol());
            System.out.println("  🛡️ Cipher: " + session.getCipherSuite());
            System.out.println("  📜 Certificate Issuer: " + certs[0].getIssuerDN().getName());

            // Check if connection is secure
            String cipher = session.getCipherSuite();
            if (cipher.contains("TLS") && (cipher.contains("256") || cipher.contains("AES"))) {
                System.out.println("  ✅ SECURE: Strong encryption detected");
            } else {
                System.out.println("  ⚠️ WARNING: Weak encryption detected");
            }

            connection.disconnect();

        } catch (Exception e) {
            System.out.println("  ❌ Error connecting: " + e.getMessage());
        }
    }

    private static void demonstrateHTTPvsHTTPS() {
        System.out.println("\n🆚 HTTP vs HTTPS Comparison:");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // HTTP (insecure)
        try {
            System.out.println("📡 HTTP Connection (INSECURE):");
            URL httpUrl = new URL("http://httpbin.org/json");
            java.net.HttpURLConnection httpConn = (java.net.HttpURLConnection) httpUrl.openConnection();
            httpConn.setConnectTimeout(5000);
            httpConn.connect();

            System.out.println("  ❌ No encryption");
            System.out.println("  ❌ No authentication");
            System.out.println("  ❌ Data can be intercepted and read");
            System.out.println("  ❌ Data can be modified in transit");

            httpConn.disconnect();

        } catch (Exception e) {
            System.out.println("  Could not connect via HTTP");
        }

        // HTTPS (secure)
        try {
            System.out.println("\n🔒 HTTPS Connection (SECURE):");
            URL httpsUrl = new URL("https://httpbin.org/json");
            HttpsURLConnection httpsConn = (HttpsURLConnection) httpsUrl.openConnection();
            httpsConn.setConnectTimeout(5000);
            httpsConn.connect();

            Optional<SSLSession> session = httpsConn.getSSLSession();

            System.out.println("  ✅ Strong encryption: " + session.get().getCipherSuite());
            System.out.println("  ✅ Server authenticated via certificate");
            System.out.println("  ✅ Data cannot be read by interceptors");
            System.out.println("  ✅ Data integrity protected");

            httpsConn.disconnect();

        } catch (Exception e) {
            System.out.println("  Error with HTTPS: " + e.getMessage());
        }
    }
}