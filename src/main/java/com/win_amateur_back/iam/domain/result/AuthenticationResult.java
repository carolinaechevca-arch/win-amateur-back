package com.win_amateur_back.iam.domain.result;

import java.util.UUID;

import com.win_amateur_back.iam.domain.enums.AccountStatus;

import lombok.Builder;

@Builder
public record AuthenticationResult(
		String accessToken,
		String refreshToken,
		String tokenType,
		Long expiresIn,
		UUID sessionId,
		UUID personId,
		UUID userAccountId,
		String email,
		AccountStatus status) {
}
