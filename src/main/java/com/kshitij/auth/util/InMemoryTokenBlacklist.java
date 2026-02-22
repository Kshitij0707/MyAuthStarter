package com.kshitij.auth.util;

import com.kshitij.auth.util.JwtUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory token blacklist.
 * Used by default. Replace with Redis in production by providing
 * your own bean that implements TokenBlacklist.
 *
 * Automatically purges expired tokens every hour so memory doesn't leak.
 */
@Component
@ConditionalOnMissingBean(value = TokenBlacklist.class, ignored = InMemoryTokenBlacklist.class)
public class InMemoryTokenBlacklist implements TokenBlacklist {

    // token -> expiry time
    private final Map<String, Date> blacklist = new ConcurrentHashMap<>();
    private final JwtUtil jwtUtil;

    public InMemoryTokenBlacklist(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void blacklist(String token) {
        try {
            Date expiry = jwtUtil.extractExpiration(token);
            blacklist.put(token, expiry);
        } catch (Exception ignored) {
            // Invalid token — no need to blacklist
        }
    }

    @Override
    public boolean isBlacklisted(String token) {
        return blacklist.containsKey(token);
    }

    /**
     * Purge expired tokens every hour.
     * Keeps memory footprint minimal for long-running apps.
     */
    @Scheduled(fixedRate = 3_600_000)
    public void purgeExpired() {
        Date now = new Date();
        blacklist.entrySet().removeIf(entry -> entry.getValue().before(now));
    }
}
