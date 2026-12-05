package com.win_amateur_back.iam.infrastructure.in.http.dto.response;

import java.util.UUID;

import lombok.Builder;

@Builder
public record SessionRefreshResponse(
        UUID sessionId, String accessToken, String refreshToken, String tokenType, Long expiresIn) {
}
