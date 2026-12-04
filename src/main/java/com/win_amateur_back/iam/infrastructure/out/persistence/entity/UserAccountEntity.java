package com.win_amateur_back.iam.infrastructure.out.persistence.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;
import com.win_amateur_back.iam.domain.enums.AccountStatus;

@Entity
@Table(name = IamDatabaseConstants.ACCOUNTS_TABLE, schema = IamDatabaseConstants.IAM_SCHEMA)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserAccountEntity {

	@Id
	@Column(name = IamDatabaseConstants.USER_ACCOUNT_ID, nullable = false, updatable = false)
	private UUID userAccountId;

	@Column(name = IamDatabaseConstants.PERSON_ID, nullable = false, updatable = false)
	private UUID personId;

	@Column(name = IamDatabaseConstants.ACCOUNT_STATUS, nullable = false, length = IamFieldLimits.ACCOUNT_STATUS_LENGTH)
	@Enumerated(EnumType.STRING)
	private AccountStatus status;

	@Column(name = IamDatabaseConstants.LAST_LOGIN_AT)
	private LocalDateTime lastLoginAt;

	@Column(name = IamDatabaseConstants.CREATED_AT, nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = IamDatabaseConstants.UPDATED_AT, nullable = false)
	private LocalDateTime updatedAt;

	public void activate(LocalDateTime activatedAt) {
		status = AccountStatus.ACTIVE;
		updatedAt = activatedAt;
	}

	public void recordSuccessfulLogin(LocalDateTime authenticatedAt) {
		lastLoginAt = authenticatedAt;
		updatedAt = authenticatedAt;
	}
}
