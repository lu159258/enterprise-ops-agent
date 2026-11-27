package com.luzihao.core.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenBlacklist {
    private final Map<String, Long> revokedAtByUser = new ConcurrentHashMap<>();

    @Value("${app.auth.jwt-expire-minutes}")
    private long expireMinutes;


    public void revoke(String userId){
        long now = System.currentTimeMillis();
        revokedAtByUser.put(userId,now);
        revokedAtByUser.entrySet().removeIf(e -> e.getValue() < now - expireMinutes * 60_000);
    }

    public boolean isRevoked(String userId,long tokenIssuedAtMillis){
        Long revokedAt = revokedAtByUser.get(userId);
        return revokedAt != null && tokenIssuedAtMillis < revokedAt;
    }

}
