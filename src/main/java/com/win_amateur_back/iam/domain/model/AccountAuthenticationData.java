package com.win_amateur_back.iam.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.win_amateur_back.iam.domain.enums.AccountStatus;

import lombok.Builder;

@Builder
public record AccountAuthenticationData(
		UUID personId,
		UUID userAccountId,
		String email,
		AccountStatus status,
		String passwordHash,
		Short failedAttempts,
		LocalDateTime lockedUntil,
		LocalDateTime credentialUpdatedAt) {
}
