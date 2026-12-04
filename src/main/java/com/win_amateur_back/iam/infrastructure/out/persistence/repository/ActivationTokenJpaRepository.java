package com.win_amateur_back.iam.infrastructure.out.persistence.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.win_amateur_back.iam.domain.enums.ActivationPurpose;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.ActivationTokenEntity;
import com.win_amateur_back.iam.infrastructure.util.ActivationPersistenceQueries;

public interface ActivationTokenJpaRepository extends JpaRepository<ActivationTokenEntity, UUID> {
    Optional<ActivationTokenEntity> findFirstByPersonIdAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
            UUID personId, ActivationPurpose purpose);

    Long countByPersonIdAndPurposeAndCreatedAtAfter(UUID personId, ActivationPurpose purpose, Instant since);

    @Modifying
    @Query(ActivationPersistenceQueries.CONSUME_OPEN_TOKENS)
    void consumeOpenTokens(
            @Param(ActivationPersistenceQueries.PERSON_ID_PARAM) UUID personId,
            @Param(ActivationPersistenceQueries.PURPOSE_PARAM) ActivationPurpose purpose,
            @Param(ActivationPersistenceQueries.AT_PARAM) Instant at);
}
