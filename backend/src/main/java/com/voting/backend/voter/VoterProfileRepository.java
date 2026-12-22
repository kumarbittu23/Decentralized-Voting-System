package com.voting.backend.voter;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface VoterProfileRepository
        extends JpaRepository<VoterProfile, UUID> {

    Optional<VoterProfile> findByUser_Id(UUID userId);

    boolean existsByUser_Id(UUID userId);
}
