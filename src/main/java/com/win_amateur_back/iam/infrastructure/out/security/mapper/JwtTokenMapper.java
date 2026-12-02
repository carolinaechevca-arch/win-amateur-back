package com.win_amateur_back.iam.infrastructure.out.security.mapper;

import java.time.LocalDateTime;

import com.win_amateur_back.iam.domain.result.IssuedTokens;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtTokenMapper {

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
