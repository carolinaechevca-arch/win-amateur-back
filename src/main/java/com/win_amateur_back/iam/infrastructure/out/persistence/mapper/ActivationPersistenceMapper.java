package com.win_amateur_back.iam.infrastructure.out.persistence.mapper;

import com.win_amateur_back.iam.domain.enums.ActivationPurpose;
import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.ActivationTokenEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.PersonEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserCredentialEntity;

public class ActivationPersistenceMapper {
    public ActivationAccount toAccount(PersonEntity person, UserAccountEntity account, UserCredentialEntity credential) {
        return ActivationAccount.builder()
                .personId(person.getPersonId())
                .accountId(account.getUserAccountId())
                .email(person.getEmail())
                .failedAttempts(credential.getFailedAttempts())
                .build();
    }

    public ActivationToken toToken(ActivationTokenEntity entity) {
        return ActivationToken.builder()
                .id(entity.getId())
                .personId(entity.getPersonId())
                .hash(entity.getTokenHash())
                .createdAt(entity.getCreatedAt())
                .expiresAt(entity.getExpiresAt())
                .build();
    }

    public ActivationTokenEntity toEntity(ActivationToken token) {
        return ActivationTokenEntity.builder()
                .id(token.id())
                .personId(token.personId())
                .tokenHash(token.hash())
                .purpose(ActivationPurpose.ACCOUNT_ACTIVATION)
                .createdAt(token.createdAt())
                .expiresAt(token.expiresAt())
                .build();
    }
}
