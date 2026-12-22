package com.voting.backend.audit.service;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

@Service
public class AuditService {

    private final JdbcTemplate jdbc;

    public AuditService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(
            UUID actorId,
            String action,
            String targetType,
            UUID targetId) {

        jdbc.update(
            """
            INSERT INTO audit_logs
            (actor_id, action, target_type, target_id)
            VALUES (?, ?, ?, ?)
            """,
            actorId,
            action,
            targetType,
            targetId
        );
    }
}
