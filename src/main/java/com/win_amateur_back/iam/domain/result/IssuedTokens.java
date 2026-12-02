package com.win_amateur_back.iam.domain.result;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record IssuedTokens(
		String accessToken,
		String refreshToken,
		String refreshTokenHash,
		Long accessTokenValiditySeconds,
		LocalDateTime refreshTokenExpiresAt) {
}
