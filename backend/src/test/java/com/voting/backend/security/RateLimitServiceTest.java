package com.voting.backend.security;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RateLimitServiceTest {

    @Autowired
    private RateLimitService service;

    @Autowired
    private StringRedisTemplate redis;

    @Test
    void requestsAboveLimitMustBeRejected() {

        String key = "test:" + UUID.randomUUID();

        try {
            assertTrue(service.allow(key, 3, 60));
            assertTrue(service.allow(key, 3, 60));
            assertTrue(service.allow(key, 3, 60));
            assertFalse(service.allow(key, 3, 60));
        } finally {
            redis.delete("voting:ratelimit:" + key);
        }
    }

    @Test
    void rateLimitKeysMustExpire() {

        String key = "test:" + UUID.randomUUID();
        String redisKey = "voting:ratelimit:" + key;

        try {
            assertTrue(service.allow(key, 5, 60));

            Long ttl = redis.getExpire(redisKey);

            assertNotNull(ttl);
            assertTrue(ttl > 0 && ttl <= 60);
        } finally {
            redis.delete(redisKey);
        }
    }
}
