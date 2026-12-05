package com.win_amateur_back.iam.infrastructure.out.security.mapper;

import java.time.LocalDateTime;
import java.util.UUID;

import com.win_amateur_back.iam.domain.model.RefreshTokenReference;
import com.win_amateur_back.iam.domain.result.IssuedTokens;

import io.vavr.control.Option;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtTokenMapper {

	public static RefreshTokenReference toRefreshReference(Option<UUID> sessionId, String hash) {
		return RefreshTokenReference.builder().sessionId(sessionId).hash(hash).build();
	}

	public static IssuedTokens toIssuedTokens(
			String accessToken,
			String refreshToken,
			String refreshTokenHash,
			Long accessTokenValiditySeconds,
			LocalDateTime refreshTokenExpiresAt) {
		return IssuedTokens.builder()
				.accessToken(accessToken)
				.refreshToken(refreshToken)
				.refreshTokenHash(refreshTokenHash)
				.accessTokenValiditySeconds(accessTokenValiditySeconds)
				.refreshTokenExpiresAt(refreshTokenExpiresAt)
				.build();
	}
}
