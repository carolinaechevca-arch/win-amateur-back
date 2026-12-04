package com.win_amateur_back.iam.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import com.win_amateur_back.iam.application.factory.AccountActivationFactory;
import com.win_amateur_back.iam.application.port.out.IActivationCodePort;
import com.win_amateur_back.iam.application.port.out.IActivationMailPort;
import com.win_amateur_back.iam.application.port.out.IActivationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IActivationTransactionPort;
import com.win_amateur_back.iam.domain.exception.ActivationError;
import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;
import com.win_amateur_back.iam.domain.service.AccountActivationPolicy;
import com.win_amateur_back.iam.testsupport.IamTestData;

import io.vavr.control.Either;
import io.vavr.control.Option;

class AccountActivationUseCaseTests {
    private static final String EMAIL = "activation@example.com";
    private static final String CODE = "061234";
    private static final Instant NOW = Instant.parse("2026-12-02T20:00:00Z");
    private static final UUID PERSON = UUID.randomUUID();
    private static final UUID ACCOUNT = UUID.randomUUID();
    private static final UUID TOKEN = UUID.randomUUID();
    private static final Short NO_FAILURES = 0;
    private static final Short ONE_FAILURE = 1;
    private static final Short MAXIMUM_FAILURES = 5;

    private final IActivationPersistencePort persistence = mock(IActivationPersistencePort.class);
    private final IActivationCodePort codes = mock(IActivationCodePort.class);
    private final IActivationMailPort mail = mock(IActivationMailPort.class);
    private final AccountActivationPolicy policy = new AccountActivationPolicy(
            Duration.ofMinutes(10), Duration.ofMinutes(1), Duration.ofHours(1), 5L, MAXIMUM_FAILURES);
    private final AccountActivationUseCase useCase = new AccountActivationUseCase(
            persistence, new DirectTransaction(), codes, mail,
            new AccountActivationFactory(codes, policy), policy, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void skipsDeliveryWhenThePendingAccountDoesNotExist() {
        when(persistence.lockPendingAccount(EMAIL)).thenReturn(Option.none());

        useCase.requestCode(EMAIL);

        verifyNoInteractions(mail);
        verify(persistence, never()).replaceToken(any(), any());
    }

    @Test
    void skipsDeliveryDuringTheResendCooldownOrWhenTheWindowLimitIsReached() {
        when(persistence.lockPendingAccount(EMAIL)).thenReturn(
                Option.of(IamTestData.activationAccount(PERSON, ACCOUNT, EMAIL, NO_FAILURES)));
        when(persistence.countIssuedSince(PERSON, NOW.minus(Duration.ofMinutes(1)))).thenReturn(1L, 0L);
        when(persistence.countIssuedSince(PERSON, NOW.minus(Duration.ofHours(1)))).thenReturn(5L);

        useCase.requestCode(EMAIL);
        useCase.requestCode(EMAIL);

        verifyNoInteractions(mail);
        verify(persistence, never()).replaceToken(any(), any());
    }

    @Test
    void refusesAnExpiredCodeWithoutRecordingAnotherFailure() {
        setupVerification(NO_FAILURES, NOW);

        assertThat(useCase.confirm(IamTestData.confirmActivation(EMAIL, CODE)))
                .isEqualTo(Either.left(ActivationError.INVALID_CODE));

        verifyNoInteractions(codes);
        verify(persistence, never()).recordFailure(any(), any(), any());
    }

    @Test
    void recordsAnIncorrectCodeBeforeReturningTheGenericError() {
        ActivationToken token = setupVerification(NO_FAILURES, NOW.plusSeconds(1));
        when(codes.matches(TOKEN, CODE, token.hash())).thenReturn(false);

        assertThat(useCase.confirm(IamTestData.confirmActivation(EMAIL, CODE)))
                .isEqualTo(Either.left(ActivationError.INVALID_CODE));

        verify(persistence).recordFailure(ACCOUNT, ONE_FAILURE, NOW);
        verify(persistence, never()).activate(any(), any(), any());
    }

    @Test
    void doesNotVerifyAgainAfterReachingTheFailureLimit() {
        setupVerification(MAXIMUM_FAILURES, NOW.plusSeconds(1));

        assertThat(useCase.confirm(IamTestData.confirmActivation(EMAIL, CODE)))
                .isEqualTo(Either.left(ActivationError.INVALID_CODE));

        verifyNoInteractions(codes);
        verify(persistence, never()).activate(any(), any(), any());
    }

    private ActivationToken setupVerification(Short failures, Instant expiresAt) {
        ActivationAccount account = IamTestData.activationAccount(PERSON, ACCOUNT, EMAIL, failures);
        ActivationToken token = IamTestData.activationToken(TOKEN, PERSON, NOW.minusSeconds(1), expiresAt);
        when(persistence.lockPendingAccount(EMAIL)).thenReturn(Option.of(account));
        when(persistence.latestOpenToken(PERSON)).thenReturn(Option.of(token));
        return token;
    }

    private static final class DirectTransaction implements IActivationTransactionPort {
        @Override
        public <T> T execute(Supplier<T> operation) {
            return operation.get();
        }
    }
}
