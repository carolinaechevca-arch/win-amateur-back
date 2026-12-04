package com.win_amateur_back.iam.infrastructure.out.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.win_amateur_back.iam.domain.enums.ActivationPurpose;
import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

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

@Entity
@Table(name = IamDatabaseConstants.ACTIVATION_TOKENS_TABLE, schema = IamDatabaseConstants.IAM_SCHEMA)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ActivationTokenEntity {
    @Id
    @Column(name = IamDatabaseConstants.ACTIVATION_TOKEN_ID, nullable = false, updatable = false)
    private UUID id;

    @Column(name = IamDatabaseConstants.PERSON_ID, nullable = false, updatable = false)
    private UUID personId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = IamDatabaseConstants.TOKEN_HASH, nullable = false, length = IamFieldLimits.ACTIVATION_TOKEN_HASH_LENGTH)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(name = IamDatabaseConstants.PURPOSE, nullable = false, length = IamFieldLimits.ACTIVATION_PURPOSE_LENGTH)
    private ActivationPurpose purpose;

    @Column(name = IamDatabaseConstants.CREATED_AT, nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = IamDatabaseConstants.EXPIRES_AT, nullable = false)
    private Instant expiresAt;

    @Column(name = IamDatabaseConstants.CONSUMED_AT)
    private Instant consumedAt;

    public void consume(Instant verifiedAt) {
        consumedAt = verifiedAt;
    }
}
