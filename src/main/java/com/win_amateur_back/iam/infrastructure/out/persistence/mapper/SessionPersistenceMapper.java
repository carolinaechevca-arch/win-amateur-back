package com.win_amateur_back.iam.infrastructure.out.persistence.mapper;

import com.win_amateur_back.iam.domain.model.AccountSession;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.PersonEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserSessionEntity;

import io.vavr.control.Option;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SessionPersistenceMapper {
    public static AccountSession toSession(UserSessionEntity entity) {
        return AccountSession.builder()
                .sessionId(entity.getSessionId())
                .userAccountId(entity.getUserAccountId())
                .refreshTokenHash(entity.getRefreshTokenHash())
                .expiresAt(entity.getExpiresAt())
                .revokedAt(Option.of(entity.getRevokedAt()))
                .build();
    }

    public static SessionTokenIdentity toTokenIdentity(AccountSession session, PersonEntity person) {
        return SessionTokenIdentity.builder()
                .sessionId(session.sessionId())
                .userAccountId(session.userAccountId())
                .personId(person.getPersonId())
                .email(person.getEmail())
                .build();
    }
}
