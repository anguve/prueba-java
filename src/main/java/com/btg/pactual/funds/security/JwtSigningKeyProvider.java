package com.btg.pactual.funds.security;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.btg.pactual.funds.config.AppProperties;

import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component
public class JwtSigningKeyProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtSigningKeyProvider.class);

    /** Secreto por defecto solo para desarrollo local (no usar en prod). */
    public static final String LOCAL_DEVELOPMENT_SECRET =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private static final int MIN_KEY_BYTES = 32;

    private final AppProperties appProperties;
    private final Environment environment;

    private SecretKey signingKey;

    public JwtSigningKeyProvider(AppProperties appProperties, Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @PostConstruct
    void init() {
        String raw = appProperties.getJwt().getSecret();
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException(
                    "app.jwt.secret no puede estar vacío. Defina JWT_SECRET (p. ej. base64:... o cadena UTF-8 >= 32 bytes).");
        }

        boolean prod = Arrays.asList(environment.getActiveProfiles()).contains("prod");
        if (prod) {
            if (LOCAL_DEVELOPMENT_SECRET.equals(raw)) {
                throw new IllegalStateException(
                        "Perfil 'prod': no se permite el secreto JWT de desarrollo. Configure JWT_SECRET con un valor aleatorio fuerte.");
            }
        } else if (LOCAL_DEVELOPMENT_SECRET.equals(raw)) {
            log.warn(
                    "JWT: se usa el secreto por defecto de desarrollo. No despliegue así. Para prod: spring.profiles.active=prod y JWT_SECRET robusto.");
        }

        byte[] material = decodeKeyMaterial(raw);
        if (material.length < MIN_KEY_BYTES) {
            throw new IllegalStateException(
                    "La clave HMAC-SHA requiere al menos %d bytes de material (%d bits). Use JWT_SECRET más largo o base64: con 32+ bytes decodificados."
                            .formatted(MIN_KEY_BYTES, MIN_KEY_BYTES * 8));
        }
        this.signingKey = Keys.hmacShaKeyFor(material);
    }

    public SecretKey signingKey() {
        return signingKey;
    }

    private static byte[] decodeKeyMaterial(String raw) {
        String trimmed = raw.trim();
        if (trimmed.regionMatches(true, 0, "base64:", 0, 7)) {
            return Base64.getDecoder().decode(trimmed.substring(7).trim());
        }
        return trimmed.getBytes(StandardCharsets.UTF_8);
    }
}
