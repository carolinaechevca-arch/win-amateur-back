package com.win_amateur_back.iam.domain.model;

import java.util.UUID;

import lombok.Builder;

@Builder
public record SessionPrincipal(UUID sessionId, UUID userAccountId) {
}
