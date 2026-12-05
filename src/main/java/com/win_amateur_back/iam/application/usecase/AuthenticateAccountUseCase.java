package com.win_amateur_back.iam.application.usecase;

import com.win_amateur_back.iam.application.factory.AuthenticationFactory;
import com.win_amateur_back.iam.application.port.in.IAuthenticateAccountServicePort;
import com.win_amateur_back.iam.application.port.out.IAccountAuthenticationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IPasswordHasherPort;
import com.win_amateur_back.iam.application.port.out.ITokenProviderPort;
import com.win_amateur_back.iam.application.util.IamApplicationConstants;
import com.win_amateur_back.iam.domain.command.AuthenticateAccountCommand;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.exception.AccountDisabledException;
import com.win_amateur_back.iam.domain.exception.AccountLockedException;
import com.win_amateur_back.iam.domain.exception.InvalidCredentialsException;
import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.model.AuthenticationSuccess;
import com.win_amateur_back.iam.domain.model.SessionTokenIdentity;
import com.win_amateur_back.iam.domain.result.AuthenticationResult;
import com.win_amateur_back.iam.domain.result.IssuedTokens;
import io.vavr.control.Either;
import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.Function;

@RequiredArgsConstructor
public class AuthenticateAccountUseCase implements IAuthenticateAccountServicePort {
    private final IAccountAuthenticationPersistencePort persistencePort;
    private final IPasswordHasherPort passwordHasherPort;
    private final ITokenProviderPort tokenProviderPort;
    private final Integer maximumFailedAttempts;
    private final Duration lockDuration;
    private final Duration failedAttemptReset;

    @Override
    public AuthenticationResult authenticate(AuthenticateAccountCommand command) {
        LocalDateTime authenticationTime = LocalDateTime.now();
        return persistencePort.findByEmail(command.email())
                .<RuntimeException>toEither(InvalidCredentialsException::new)
                .flatMap(account -> checkAccountStatus(account, authenticationTime))
                .flatMap(account -> verifyPassword(account, command.password(), authenticationTime))
                .map(account -> startSession(account, command, authenticationTime))
                .getOrElseThrow(Function.identity());
    }

    private AuthenticationResult startSession(
            AccountAuthenticationData account,
            AuthenticateAccountCommand command,
            LocalDateTime authenticationTime) {
        SessionTokenIdentity identity = AuthenticationFactory.createTokenIdentity(account);
        IssuedTokens tokens = tokenProviderPort.issue(identity, authenticationTime);
        AuthenticationSuccess session = AuthenticationFactory.createSession(identity, tokens, command, authenticationTime);
        persistencePort.recordSuccessfulAuthentication(session);
        return AuthenticationFactory.toResult(account, tokens, session);
    }

    private Either<RuntimeException, AccountAuthenticationData> checkAccountStatus(
            AccountAuthenticationData account,
            LocalDateTime authenticationTime) {
        Boolean isLocked = account.status() == AccountStatus.LOCKED
                || Option.of(account.lockedUntil()).exists(expiration -> expiration.isAfter(authenticationTime));
        return Option.<RuntimeException>when(isLocked, AccountLockedException::new)
                .orElse(() -> Option.when(account.status() != AccountStatus.ACTIVE, AccountDisabledException::new))
                .fold(() -> Either.right(account), Either::left);
    }

    private Either<RuntimeException, AccountAuthenticationData> verifyPassword(
            AccountAuthenticationData account,
            String password,
            LocalDateTime authenticationTime) {
        Boolean matches = passwordHasherPort.matches(password, account.passwordHash());
        return Option.when(Boolean.TRUE.equals(matches), account)
                .toEither(() -> recordFailedAttempt(account, authenticationTime));
    }

    private RuntimeException recordFailedAttempt(AccountAuthenticationData account, LocalDateTime authenticationTime) {
        Boolean resetAttempts = account.credentialUpdatedAt()
                .plus(failedAttemptReset)
                .isBefore(authenticationTime);
        Integer currentAttempts = resetAttempts
                ? IamApplicationConstants.NO_FAILED_ATTEMPTS.intValue()
                : account.failedAttempts().intValue();
        Short nextAttempts = Integer.valueOf(currentAttempts + IamApplicationConstants.FAILED_ATTEMPT_INCREMENT).shortValue();
        Option<LocalDateTime> lockedUntil = Option.when(nextAttempts >= maximumFailedAttempts,
                () -> authenticationTime.plus(lockDuration));

        persistencePort.recordFailedAttempt(
                account.userAccountId(),
                nextAttempts,
                lockedUntil,
                authenticationTime);

        return lockedUntil.<RuntimeException>map(expiration -> new AccountLockedException())
                .getOrElse(InvalidCredentialsException::new);
    }
}
