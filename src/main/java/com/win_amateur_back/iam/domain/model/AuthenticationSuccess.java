package com.win_amateur_back.iam.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;

@Builder
public record AuthenticationSuccess(
		UUID userAccountId,
		UUID sessionId,
		String refreshTokenHash,
		String deviceId,
		LocalDateTime refreshTokenExpiresAt,
		LocalDateTime authenticatedAt) {
}
