package com.win_amateur_back.iam.application.port.out;

import java.time.LocalDateTime;
import java.util.UUID;

import com.win_amateur_back.iam.domain.model.AccountSession;
import com.win_amateur_back.iam.domain.model.RefreshTokenReference;
import com.win_amateur_back.iam.domain.model.SessionPrincipal;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;

import io.vavr.control.Option;

public interface ISessionPersistencePort {
    Option<AccountSession> lock(RefreshTokenReference reference);

    Option<SessionTokenIdentity> findActiveIdentity(AccountSession session);

    void rotate(UUID sessionId, String refreshTokenHash);

    void revoke(UUID sessionId, UUID userAccountId, LocalDateTime revokedAt);

    Boolean isActive(SessionPrincipal principal, LocalDateTime now);
}
