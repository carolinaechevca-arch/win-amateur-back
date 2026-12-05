package com.win_amateur_back.iam.domain.model;

import java.util.UUID;

import lombok.Builder;

@Builder
public record SessionTokenIdentity(UUID sessionId, UUID userAccountId, UUID personId, String email) {
}
