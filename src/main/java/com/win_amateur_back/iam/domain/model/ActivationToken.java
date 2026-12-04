package com.win_amateur_back.iam.domain.model;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ActivationToken(UUID id, UUID personId, String hash, Instant createdAt, Instant expiresAt) {
}
