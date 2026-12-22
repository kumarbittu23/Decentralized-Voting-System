package com.voting.backend.security;

import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

    private final StringRedisTemplate redis;

    private static final DefaultRedisScript<Long> SCRIPT =
        new DefaultRedisScript<>(
            """
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[1])
            end
            return count
            """,
            Long.class
        );

    public RateLimitService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean allow(
            String key, int limit, long seconds) {

        if (limit <= 0 || seconds <= 0) {
            throw new IllegalArgumentException(
                "Invalid rate limit"
            );
        }

        Long count = redis.execute(
            SCRIPT,
            List.of("voting:ratelimit:" + key),
            Long.toString(seconds)
        );

        return count != null && count <= limit;
    }
}
