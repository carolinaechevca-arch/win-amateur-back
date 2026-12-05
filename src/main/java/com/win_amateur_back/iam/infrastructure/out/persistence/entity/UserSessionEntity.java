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

import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

@Entity
@Table(name = IamDatabaseConstants.SESSIONS_TABLE, schema = IamDatabaseConstants.IAM_SCHEMA)
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserSessionEntity {
	@Id
	@Column(name = IamDatabaseConstants.SESSION_ID, nullable = false, updatable = false)
	private UUID sessionId;

	@Column(name = IamDatabaseConstants.USER_ACCOUNT_ID, nullable = false, updatable = false)
	private UUID userAccountId;

	@Column(name = IamDatabaseConstants.REFRESH_TOKEN_HASH, nullable = false, length = IamFieldLimits.REFRESH_TOKEN_HASH_LENGTH)
	private String refreshTokenHash;

	@Column(name = IamDatabaseConstants.DEVICE_ID, length = IamFieldLimits.DEVICE_ID_LENGTH)
	private String deviceId;

	@Column(name = IamDatabaseConstants.EXPIRES_AT, nullable = false)
	private LocalDateTime expiresAt;

	@Column(name = IamDatabaseConstants.REVOKED_AT)
	private LocalDateTime revokedAt;

	@Column(name = IamDatabaseConstants.CREATED_AT, nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public void rotate(String refreshedTokenHash) {
		refreshTokenHash = refreshedTokenHash;
	}
}
