package com.win_amateur_back.iam.infrastructure.out.security.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.nimbusds.jwt.SignedJWT;
import com.win_amateur_back.iam.domain.result.IssuedTokens;

class JwtTokenProviderAdapterTests {
	@Test
	void issuesSignedAccessAndOpaqueRefreshTokens() throws Exception {
		JwtTokenProviderAdapter provider = new JwtTokenProviderAdapter(
				"0123456789012345678901234567890123456789012345678901234567890123",
				"win-amateur-test",
				Duration.ofMinutes(15),
				Duration.ofDays(30));
		UUID personId = UUID.randomUUID();
		UUID accountId = UUID.randomUUID();

		IssuedTokens tokens = provider.issue(personId, accountId, "player@example.com", LocalDateTime.now());
		SignedJWT jwt = SignedJWT.parse(tokens.accessToken());

		assertThat(jwt.getJWTClaimsSet().getIssuer()).isEqualTo("win-amateur-test");
		assertThat(jwt.getJWTClaimsSet().getSubject()).isEqualTo(accountId.toString());
		assertThat(jwt.getJWTClaimsSet().getStringClaim("person_id")).isEqualTo(personId.toString());
		assertThat(tokens.refreshToken()).isNotBlank();
		assertThat(tokens.refreshTokenHash()).hasSize(64);
		assertThat(tokens.accessTokenValiditySeconds()).isEqualTo(900L);
	}
}
