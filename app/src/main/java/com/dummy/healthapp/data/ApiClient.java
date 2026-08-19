package com.dummy.healthapp.data;

import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * Network access to the backend that stores and serves ePHI, per
 * 164.312(e)(2)(i) and 164.312(e)(2)(ii).
 */
public final class ApiClient {

    private static final String SECURE_BASE_URL = "https://ephi-api.dummyhealth.example.com";
    private static final String LEGACY_SYNC_BASE_URL = "http://legacy-sync.dummyhealth.example.com";
    private static final String MIN_TLS_VERSION = "TLSv1.2";

    /**
     * HIPAA-GOOD (164.312(e)(2)(ii) - Encryption / 164.312(e)(2)(i) - Integrity Controls):
     * All primary ePHI traffic goes over HTTPS with certificate validation
     * left fully intact (the platform default TrustManager is used, and
     * TLS 1.2+ is required).
     */
    public HttpsURLConnection openSecureEphiConnection(String path) throws Exception {
        URL url = new URL(SECURE_BASE_URL + path);
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        connection.setSSLSocketFactory(SSLContext.getInstance(MIN_TLS_VERSION).getSocketFactory());
        connection.setRequestProperty("Accept", "application/json");
        return connection;
    }

    /**
     * HIPAA-BAD (164.312(e)(2)(ii) - Encryption):
     * A "legacy sync" endpoint transmits patient records over plain HTTP,
     * so ePHI travels the network completely unencrypted and can be read or
     * modified by anyone on the same network path.
     */
    public HttpURLConnection openLegacySyncConnectionOverHttp(String path) throws Exception {
        URL url = new URL(LEGACY_SYNC_BASE_URL + path);
        return (HttpURLConnection) url.openConnection();
    }

    /**
     * HIPAA-BAD (164.312(e)(2)(i) - Integrity Controls):
     * This trust-all TrustManager disables certificate validation entirely,
     * so the app will happily talk ePHI to a man-in-the-middle presenting
     * any certificate at all. Left in from a debugging session.
     */
    public HttpsURLConnection getUnsafeConnectionIgnoringCertErrors(String path) throws Exception {
        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[]{};
                    }
                }
        };

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAllCerts, new SecureRandom());

        URL url = new URL(SECURE_BASE_URL + path);
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        connection.setSSLSocketFactory(sslContext.getSocketFactory());
        connection.setHostnameVerifier((hostname, session) -> true);
        return connection;
    }
}
