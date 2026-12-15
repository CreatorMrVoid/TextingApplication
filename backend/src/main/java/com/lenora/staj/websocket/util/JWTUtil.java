package com.lenora.staj.websocket.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Component
public class JWTUtil {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms:86400000}")
    private long expirationMs;

    @Value("${app.jwt.issuer:texting-application}")
    private String issuer;

    private Algorithm algorithm;
    private JWTVerifier verifier;

    @PostConstruct
    void init() {
        if (!StringUtils.hasText(jwtSecret) || jwtSecret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET must be configured and at least 32 characters long.");
        }
        this.algorithm = Algorithm.HMAC256(jwtSecret);
        this.verifier = JWT.require(algorithm)
                .withIssuer(issuer)
                .build();
    }

    public String createJWT(String username) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(username)
                .withClaim("userName", username)
                .withIssuedAt(now)
                .withExpiresAt(now.plusMillis(expirationMs))
                .sign(algorithm);
    }

    public String extractUsername(String token) {
        DecodedJWT decoded = verifier.verify(token);
        String subject = decoded.getSubject();
        if (StringUtils.hasText(subject)) {
            return subject;
        }
        return decoded.getClaim("userName").asString();
    }

    public boolean validate(String token, String username) {
        try {
            String tokenUser = extractUsername(token);
            return StringUtils.hasText(tokenUser) && tokenUser.equals(username);
        } catch (JWTVerificationException ex) {
            return false;
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}
