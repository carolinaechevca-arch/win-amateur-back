package com.win_amateur_back.iam.infrastructure.out.persistence.adapter;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.win_amateur_back.iam.application.port.out.ISessionPersistencePort;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.domain.model.AccountSession;
import com.win_amateur_back.iam.domain.model.RefreshTokenReference;
import com.win_amateur_back.iam.domain.model.SessionPrincipal;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.mapper.SessionPersistenceMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.PersonJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserAccountJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserSessionJpaRepository;

import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JpaSessionAdapter implements ISessionPersistencePort {
    private final UserSessionJpaRepository sessions;
    private final UserAccountJpaRepository accounts;
    private final PersonJpaRepository persons;

    @Override
    public Option<AccountSession> lock(RefreshTokenReference reference) {
        return Option.ofOptional(reference.sessionId().fold(
                        () -> sessions.findByRefreshTokenHash(reference.hash()), sessions::findBySessionId))
                .map(SessionPersistenceMapper::toSession);
    }

    @Override
    public Option<SessionTokenIdentity> findActiveIdentity(AccountSession session) {
        return Option.ofOptional(accounts.findById(session.userAccountId())
                .filter(account -> account.getStatus() == AccountStatus.ACTIVE)
                .map(UserAccountEntity::getPersonId)
                .flatMap(persons::findById)
                .filter(person -> person.getIdentityStatus() == IdentityStatus.ACTIVE)
                .map(person -> SessionPersistenceMapper.toTokenIdentity(session, person)));
    }

    @Override
    public void rotate(UUID sessionId, String refreshTokenHash) {
        sessions.getReferenceById(sessionId).rotate(refreshTokenHash);
    }

    @Override
    @Transactional
    public void revoke(UUID sessionId, UUID userAccountId, LocalDateTime revokedAt) {
        sessions.revoke(sessionId, userAccountId, revokedAt);
    }

    @Override
    public Boolean isActive(SessionPrincipal principal, LocalDateTime now) {
        return sessions.existsBySessionIdAndUserAccountIdAndRevokedAtIsNullAndExpiresAtAfter(
                principal.sessionId(), principal.userAccountId(), now);
    }
}
