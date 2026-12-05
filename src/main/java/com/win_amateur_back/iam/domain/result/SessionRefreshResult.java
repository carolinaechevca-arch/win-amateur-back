package com.win_amateur_back.iam.domain.result;

import java.util.UUID;

import lombok.Builder;

@Builder
public record SessionRefreshResult(
        UUID sessionId, String accessToken, String refreshToken, String tokenType, Long expiresIn) {
}
