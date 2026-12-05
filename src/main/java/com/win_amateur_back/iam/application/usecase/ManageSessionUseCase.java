package com.win_amateur_back.iam.application.usecase;

import java.time.Clock;
import java.time.LocalDateTime;

import com.win_amateur_back.iam.application.factory.AuthenticationFactory;
import com.win_amateur_back.iam.application.port.in.IManageSessionServicePort;
import com.win_amateur_back.iam.application.port.out.ISessionPersistencePort;
import com.win_amateur_back.iam.application.port.out.ISessionTransactionPort;
import com.win_amateur_back.iam.application.port.out.ITokenProviderPort;
import com.win_amateur_back.iam.domain.exception.SessionError;
import com.win_amateur_back.iam.domain.model.AccountSession;
import com.win_amateur_back.iam.domain.model.RefreshTokenReference;
import com.win_amateur_back.iam.domain.model.SessionPrincipal;
import com.win_amateur_back.iam.domain.result.IssuedTokens;
import com.win_amateur_back.iam.domain.result.SessionRefreshResult;

import io.vavr.control.Either;
import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ManageSessionUseCase implements IManageSessionServicePort {
    private final ISessionPersistencePort persistence;
    private final ISessionTransactionPort transaction;
    private final ITokenProviderPort tokens;
    private final Clock clock;

    @Override
    public Either<SessionError, SessionRefreshResult> refresh(String refreshToken) {
        return tokens.readRefreshToken(refreshToken)
                .flatMap(reference -> transaction.execute(() -> refreshLockedSession(reference)))
                .toEither(SessionError.INVALID_REFRESH_TOKEN);
    }

    private Option<SessionRefreshResult> refreshLockedSession(RefreshTokenReference reference) {
        return persistence.lock(reference)
                .filter(session -> session.isActiveAt(LocalDateTime.now(clock)))
                .flatMap(session -> rotateOrRevoke(session, reference));
    }

    private Option<SessionRefreshResult> rotateOrRevoke(AccountSession session, RefreshTokenReference reference) {
        return Option.when(session.refreshTokenHash().equals(reference.hash()), session)
                .onEmpty(() -> persistence.revoke(session.sessionId(), session.userAccountId(), LocalDateTime.now(clock)))
                .flatMap(persistence::findActiveIdentity)
                .map(identity -> {
                    IssuedTokens issued = tokens.issue(identity, LocalDateTime.now(clock));
                    persistence.rotate(identity.sessionId(), issued.refreshTokenHash());
                    return AuthenticationFactory.toRefreshResult(identity.sessionId(), issued);
                });
    }

    @Override
    public Boolean isActive(SessionPrincipal principal) {
        return persistence.isActive(principal, LocalDateTime.now(clock));
    }

    @Override
    public void logout(SessionPrincipal principal) {
        persistence.revoke(principal.sessionId(), principal.userAccountId(), LocalDateTime.now(clock));
    }
}
