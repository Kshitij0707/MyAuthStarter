package com.kshitij.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * All auth module config lives here.
 * Consuming project sets these in application.properties:
 *
 *   auth.jwt.secret=your-256-bit-secret
 *   auth.jwt.expiration-ms=86400000
 *   auth.public-paths=/health,/docs/**
 */
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

    private final Jwt jwt = new Jwt();

    /**
     * Additional public paths the consuming project wants to expose
     * without authentication. Auth endpoints (/auth/**) are always public.
     */
    private List<String> publicPaths = List.of();

    public Jwt getJwt() {
        return jwt;
    }

    public List<String> getPublicPaths() {
        return publicPaths;
    }

    public void setPublicPaths(List<String> publicPaths) {
        this.publicPaths = publicPaths;
    }

    public static class Jwt {

        /**
         * HMAC-SHA secret key. Must be at least 256 bits (32 characters).
         * Override this in every project — never use the default in production.
         */
        private String secret = "CHANGE_ME_TO_A_SECURE_256_BIT_SECRET_KEY_AT_LEAST_32_CHARS";

        /**
         * Token validity in milliseconds. Default: 24 hours.
         */
        private long expirationMs = 86_400_000L;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }
}
