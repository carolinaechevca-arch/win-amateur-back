package com.win_amateur_back.iam.infrastructure.out.persistence.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.win_amateur_back.iam.application.util.IamApplicationConstants;
import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

@Entity
@Table(name = IamDatabaseConstants.CREDENTIALS_TABLE, schema = IamDatabaseConstants.IAM_SCHEMA)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserCredentialEntity {
	@Id
	@Column(name = IamDatabaseConstants.USER_ACCOUNT_ID, nullable = false, updatable = false)
	private UUID userAccountId;

	@Column(name = IamDatabaseConstants.PASSWORD_HASH, nullable = false, length = IamFieldLimits.PASSWORD_HASH_LENGTH)
	private String passwordHash;

	@Column(name = IamDatabaseConstants.PASSWORD_CHANGED_AT, nullable = false)
	private LocalDateTime passwordChangedAt;

	@Column(name = IamDatabaseConstants.FAILED_ATTEMPTS, nullable = false)
	@Builder.Default
	private Short failedAttempts = IamApplicationConstants.NO_FAILED_ATTEMPTS;

	@Column(name = IamDatabaseConstants.LOCKED_UNTIL)
	private LocalDateTime lockedUntil;

	@Column(name = IamDatabaseConstants.CREATED_AT, nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = IamDatabaseConstants.UPDATED_AT, nullable = false)
	private LocalDateTime updatedAt;

	public void recordFailedAttempt(Short attempts, LocalDateTime lockExpiration, LocalDateTime attemptedAt) {
		failedAttempts = attempts;
		lockedUntil = lockExpiration;
		updatedAt = attemptedAt;
	}

	public void recordSuccessfulAuthentication(LocalDateTime authenticatedAt) {
		resetFailedAttempts(authenticatedAt);
	}

	public void resetFailedAttempts(LocalDateTime resetAt) {
		failedAttempts = IamApplicationConstants.NO_FAILED_ATTEMPTS;
		lockedUntil = null;
		updatedAt = resetAt;
	}
}
