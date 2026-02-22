package com.kshitij.auth.util;

/**
 * Token blacklist contract.
 * Default implementation is in-memory (InMemoryTokenBlacklist).
 *
 * For production, provide a Redis-backed bean that implements this interface
 * and Spring will use yours instead (due to @ConditionalOnMissingBean).
 *
 * Example Redis implementation:
 *   @Service
 *   @Primary
 *   public class RedisTokenBlacklist implements TokenBlacklist { ... }
 */
public interface TokenBlacklist {
    void blacklist(String token);
    boolean isBlacklisted(String token);
}
