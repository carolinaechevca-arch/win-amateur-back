package com.win_amateur_back.iam.infrastructure.in.http.dto.response;

import java.util.UUID;

import lombok.Builder;

@Builder
public record AuthenticationResponse(
		String accessToken,
		String refreshToken,
		String tokenType,
		Long expiresIn,
		UUID sessionId,
		UUID personId,
		UUID userAccountId,
		String email,
		String status) {
}
