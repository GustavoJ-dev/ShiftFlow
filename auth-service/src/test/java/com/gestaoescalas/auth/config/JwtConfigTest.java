package com.gestaoescalas.auth.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtConfigTest {

    @TempDir
    Path tempDir;

    private JwtConfig jwtConfig;
    private RSAPrivateKey privateKey;
    private RSAPublicKey publicKey;

    @BeforeEach
    void setUp() throws Exception {
        jwtConfig = new JwtConfig();

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        privateKey = (RSAPrivateKey) keyPair.getPrivate();
        publicKey = (RSAPublicKey) keyPair.getPublic();

        Path privateKeyFile = tempDir.resolve("private.pem");
        Path publicKeyFile = tempDir.resolve("public.pem");

        Files.writeString(privateKeyFile, toPem(
                "PRIVATE KEY",
                privateKey.getEncoded()
        ));

        Files.writeString(publicKeyFile, toPem(
                "PUBLIC KEY",
                publicKey.getEncoded()
        ));

        org.springframework.test.util.ReflectionTestUtils.setField(
                jwtConfig, "privateKeyPath", privateKeyFile.toString()
        );

        org.springframework.test.util.ReflectionTestUtils.setField(
                jwtConfig, "publicKeyPath", publicKeyFile.toString()
        );
    }

    @Test
    void shouldLoadRsaPrivateKeyFromPem() throws Exception {

        RSAPrivateKey result = jwtConfig.rsaPrivateKey();

        assertNotNull(result);
        assertEquals(privateKey.getModulus(), result.getModulus());
        assertEquals(privateKey.getPrivateExponent(), result.getPrivateExponent());
    }

    @Test
    void shouldLoadRsaPublicKeyFromPem() throws Exception {

        RSAPublicKey result = jwtConfig.rsaPublicKey();

        assertNotNull(result);
        assertEquals(publicKey.getModulus(), result.getModulus());
        assertEquals(publicKey.getPublicExponent(), result.getPublicExponent());
    }

    @Test
    void shouldCreateJwtEncoder() {

        JwtEncoder encoder = jwtConfig.jwtEncoder(privateKey, publicKey);

        assertNotNull(encoder);
    }

    @Test
    void shouldCreateJwtDecoder() {

        JwtDecoder decoder = jwtConfig.jwtDecoder(publicKey);

        assertNotNull(decoder);
    }

    private String toPem(String type, byte[] encoded) {
        String base64 = Base64.getMimeEncoder(
                64,
                new byte[]{'\n'}
        ).encodeToString(encoded);

        return "-----BEGIN " + type + "-----\n"
                + base64
                + "\n-----END " + type + "-----";
    }
}
