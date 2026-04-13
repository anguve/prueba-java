package com.btg.pactual.funds.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.btg.pactual.funds.config.AppProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Service
public class JwtService {

    private final AppProperties appProperties;
    private final JwtSigningKeyProvider signingKeyProvider;

    public JwtService(AppProperties appProperties, JwtSigningKeyProvider signingKeyProvider) {
        this.appProperties = appProperties;
        this.signingKeyProvider = signingKeyProvider;
    }

    public String createAccessToken(String userId, String email, String role) {
        long now = System.currentTimeMillis();
        long exp = now + appProperties.getJwt().getExpirationMs();
        SecretKey key = signingKeyProvider.signingKey();
        var builder = Jwts.builder()
                .subject(userId)
                .claim("email", email)
                .claim("role", role)
                .issuedAt(new Date(now))
                .expiration(new Date(exp))
                .signWith(key);

        String issuer = appProperties.getJwt().getIssuer();
        if (StringUtils.hasText(issuer)) {
            builder.issuer(issuer.trim());
        }

        return builder.compact();
    }

    public String extractUserId(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        try {
            parseClaims(token.trim());
            return true;
        } catch (JwtException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        String compact = token.trim();
        SecretKey key = signingKeyProvider.signingKey();
        long skew = appProperties.getJwt().getClockSkewSeconds();
        var parserBuilder = Jwts.parser().verifyWith(key).clockSkewSeconds(skew);

        String issuer = appProperties.getJwt().getIssuer();
        if (StringUtils.hasText(issuer)) {
            parserBuilder = parserBuilder.requireIssuer(issuer.trim());
        }

        return parserBuilder.build().parseSignedClaims(compact).getPayload();
    }
}
