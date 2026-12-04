package com.win_amateur_back.iam.application.usecase;

import com.win_amateur_back.iam.application.factory.AccountActivationFactory;
import com.win_amateur_back.iam.application.port.in.IAccountActivationServicePort;
import com.win_amateur_back.iam.application.port.out.IActivationCodePort;
import com.win_amateur_back.iam.application.port.out.IActivationMailPort;
import com.win_amateur_back.iam.application.port.out.IActivationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IActivationTransactionPort;
import com.win_amateur_back.iam.application.util.AccountActivationConstants;
import com.win_amateur_back.iam.application.util.IamApplicationConstants;
import com.win_amateur_back.iam.domain.command.ConfirmAccountActivationCommand;
import com.win_amateur_back.iam.domain.exception.ActivationError;
import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;
import com.win_amateur_back.iam.domain.result.ActivationResult;
import com.win_amateur_back.iam.domain.service.AccountActivationPolicy;
import io.vavr.control.Either;
import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.Instant;

@RequiredArgsConstructor
public class AccountActivationUseCase implements IAccountActivationServicePort {
    private final IActivationPersistencePort persistence;
    private final IActivationTransactionPort transaction;
    private final IActivationCodePort codes;
    private final IActivationMailPort mail;
    private final AccountActivationFactory factory;
    private final AccountActivationPolicy policy;
    private final Clock clock;

    @Override
    public void requestCode(String email) {
        String code = codes.generate();
        transaction.execute(() -> persistence.lockPendingAccount(email)
                        .flatMap(account -> issue(account, code, clock.instant())))
                .peek(account -> mail.sendCode(account.email(), code));
    }

    private Option<ActivationAccount> issue(ActivationAccount account, String code, Instant now) {
        Long sendsDuringDelay = persistence.countIssuedSince(account.personId(), policy.resendDelayStart(now));
        return Option.when(AccountActivationConstants.NO_SENDS.equals(sendsDuringDelay), account)
                .filter(candidate -> policy.canSend(
                        persistence.countIssuedSince(candidate.personId(), policy.resendWindowStart(now))))
                .peek(candidate -> persistence.replaceToken(candidate, factory.create(candidate, code, now)));
    }

    @Override
    public Either<ActivationError, ActivationResult> confirm(ConfirmAccountActivationCommand command) {
        return transaction.execute(() -> persistence.lockPendingAccount(command.email())
                .toEither(ActivationError.INVALID_CODE)
                .flatMap(account -> checkCode(account, command.code(), clock.instant())));
    }

    private Either<ActivationError, ActivationResult> checkCode(ActivationAccount account, String code, Instant now) {
        return persistence.latestOpenToken(account.personId())
                .filter(token -> policy.canVerify(account, token, now))
                .toEither(ActivationError.INVALID_CODE)
                .flatMap(token -> applyVerification(account, token, code, now));
    }

    private Either<ActivationError, ActivationResult> applyVerification(
            ActivationAccount account, ActivationToken token, String code, Instant now) {
        return Option.when(codes.matches(token.id(), code, token.hash()), token)
                .toEither(ActivationError.INVALID_CODE)
                .peek(validToken -> persistence.activate(account, validToken, now))
                .peekLeft(error -> persistence.recordFailure(account.accountId(), nextFailureCount(account), now))
                .map(validToken -> ActivationResult.ACTIVATED);
    }

    private Short nextFailureCount(ActivationAccount account) {
        return Integer.valueOf(account.failedAttempts() + IamApplicationConstants.FAILED_ATTEMPT_INCREMENT).shortValue();
    }
}
