package com.win_amateur_back.iam.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import io.vavr.control.Option;
import lombok.Builder;

@Builder
public record AccountSession(
        UUID sessionId, UUID userAccountId, String refreshTokenHash,
        LocalDateTime expiresAt, Option<LocalDateTime> revokedAt) {

    public Boolean isActiveAt(LocalDateTime now) {
        return revokedAt.isEmpty() && expiresAt.isAfter(now);
    }
}
