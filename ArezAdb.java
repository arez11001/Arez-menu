package com.aresb.arez;

import android.content.Context;
import android.os.Build;

import io.github.muntashirakon.adb.AbsAdbConnectionManager;
import io.github.muntashirakon.adb.AdbStream;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;

/** Arez's ADB connection: pairs with Wireless Debugging, then runs shell commands on this device. */
public class ArezAdb extends AbsAdbConnectionManager {
    private static ArezAdb instance;

    private final PrivateKey privateKey;
    private final Certificate certificate;

    public static synchronized ArezAdb get(Context ctx) throws Exception {
        if (instance == null) instance = new ArezAdb(ctx.getApplicationContext());
        return instance;
    }

    private ArezAdb(Context ctx) throws Exception {
        setApi(Build.VERSION.SDK_INT);
        File keyFile = new File(ctx.getFilesDir(), "arez.key");
        File certFile = new File(ctx.getFilesDir(), "arez.crt");
        if (!keyFile.exists() || !certFile.exists()) generate(keyFile, certFile);
        privateKey = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(readAll(keyFile)));
        try (InputStream in = new FileInputStream(certFile)) {
            certificate = CertificateFactory.getInstance("X.509").generateCertificate(in);
        }
    }

    private static void generate(File keyFile, File certFile) throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        KeyPair kp = g.generateKeyPair();
        X500Name name = new X500Name("CN=Arez");
        long now = System.currentTimeMillis();
        X509v3CertificateBuilder b = new JcaX509v3CertificateBuilder(
                name, BigInteger.valueOf(now), new Date(now - 86400000L),
                new Date(now + 3650L * 86400000L), name, kp.getPublic());
        ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA").build(kp.getPrivate());
        X509Certificate cert = new JcaX509CertificateConverter().getCertificate(b.build(signer));
        try (FileOutputStream o = new FileOutputStream(keyFile)) { o.write(kp.getPrivate().getEncoded()); }
        try (FileOutputStream o = new FileOutputStream(certFile)) { o.write(cert.getEncoded()); }
    }

    private static byte[] readAll(File f) throws Exception {
        try (InputStream in = new FileInputStream(f)) { return readAll(in); }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        return out.toByteArray();
    }

    @Override protected PrivateKey getPrivateKey() { return privateKey; }
    @Override protected Certificate getCertificate() { return certificate; }
    @Override protected String getDeviceName() { return "Arez (made by ares.b)"; }

    /** Runs one shell command through ADB and returns its output. */
    public String shell(String command) throws Exception {
        AdbStream stream = openStream("shell:" + command);
        try (InputStream in = stream.openInputStream()) {
            return new String(readAll(in)).trim();
        } finally {
            try { stream.close(); } catch (Exception ignored) { }
        }
    }
}
