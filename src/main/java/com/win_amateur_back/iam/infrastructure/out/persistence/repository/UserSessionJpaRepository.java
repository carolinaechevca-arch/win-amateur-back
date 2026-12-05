package com.win_amateur_back.iam.infrastructure.out.persistence.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserSessionEntity;
import com.win_amateur_back.iam.infrastructure.util.SessionPersistenceQueries;

import jakarta.persistence.LockModeType;

public interface UserSessionJpaRepository extends JpaRepository<UserSessionEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserSessionEntity> findBySessionId(UUID sessionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserSessionEntity> findByRefreshTokenHash(String refreshTokenHash);

    Boolean existsBySessionIdAndUserAccountIdAndRevokedAtIsNullAndExpiresAtAfter(
            UUID sessionId, UUID userAccountId, LocalDateTime now);

    @Modifying
    @Query(SessionPersistenceQueries.REVOKE)
    void revoke(UUID sessionId, UUID userAccountId, LocalDateTime revokedAt);
}
