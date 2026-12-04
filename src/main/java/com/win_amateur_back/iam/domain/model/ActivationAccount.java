package com.win_amateur_back.iam.domain.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record ActivationAccount(UUID personId, UUID accountId, String email, Short failedAttempts) {
}
