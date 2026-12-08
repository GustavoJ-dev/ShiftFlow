
package com.gestaoescalas.auth.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SecurityConfigTest {

    private static final Path PRIVATE_KEY_PATH;
    private static final Path PUBLIC_KEY_PATH;

    static {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);

            KeyPair keyPair = generator.generateKeyPair();

            Path directory = Files.createTempDirectory("shiftflow-test-keys");

            PRIVATE_KEY_PATH = directory.resolve("private.pem");
            PUBLIC_KEY_PATH = directory.resolve("public.pem");

            String privateKey = """
                    -----BEGIN PRIVATE KEY-----
                    %s
                    -----END PRIVATE KEY-----
                    """.formatted(
                    Base64.getMimeEncoder(64, new byte[]{'\n'})
                            .encodeToString(keyPair.getPrivate().getEncoded())
            );

            String publicKey = """
                    -----BEGIN PUBLIC KEY-----
                    %s
                    -----END PUBLIC KEY-----
                    """.formatted(
                    Base64.getMimeEncoder(64, new byte[]{'\n'})
                            .encodeToString(keyPair.getPublic().getEncoded())
            );

            Files.writeString(PRIVATE_KEY_PATH, privateKey);
            Files.writeString(PUBLIC_KEY_PATH, publicKey);

        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.private-key", PRIVATE_KEY_PATH::toString);
        registry.add("app.jwt.public-key", PUBLIC_KEY_PATH::toString);

        registry.add("initial-admin.name", () -> "Admin Test");
        registry.add("initial-admin.email", () -> "admin@test.com");
        registry.add("initial-admin.password", () -> "test-password");
    }

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @Test
    void contextLoads() {
        assertNotNull(securityConfig);
    }

    @Test
    void shouldGrantOnlyPasswordChangeAuthorityWhenRequired() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("1")
                .claim("role", "ADMIN")
                .claim("must_change_password", true)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_PASSWORD_CHANGE_REQUIRED"));
        assertFalse(authorities.contains("ROLE_ADMIN"));
    }

    @Test
    void shouldGrantRoleAuthorityWhenPasswordChangeIsNotRequired() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("1")
                .claim("role", "ADMIN")
                .claim("must_change_password", false)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_ADMIN"));
    }
}
