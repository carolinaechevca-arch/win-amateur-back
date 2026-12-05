package com.win_amateur_back.iam.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.win_amateur_back.iam.application.port.out.IAccountAuthenticationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IPasswordHasherPort;
import com.win_amateur_back.iam.application.port.out.ITokenProviderPort;
import com.win_amateur_back.iam.domain.command.AuthenticateAccountCommand;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.exception.AccountDisabledException;
import com.win_amateur_back.iam.domain.exception.AccountLockedException;
import com.win_amateur_back.iam.domain.exception.InvalidCredentialsException;
import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.result.AuthenticationResult;
import com.win_amateur_back.iam.domain.result.IssuedTokens;
import com.win_amateur_back.iam.testsupport.IamTestData;

import io.vavr.control.Option;

class AuthenticateAccountUseCaseTests {
	private static final UUID PERSON_ID = UUID.randomUUID();
	private static final UUID ACCOUNT_ID = UUID.randomUUID();
	private static final String EMAIL = "player@example.com";
	private static final String PASSWORD = "StrongPassword1!";
	private static final String PASSWORD_HASH = "password-hash";
	private static final Short NO_FAILED_ATTEMPTS = 0;

	private IAccountAuthenticationPersistencePort persistencePort;
	private IPasswordHasherPort passwordHasherPort;
	private ITokenProviderPort tokenProviderPort;
	private AuthenticateAccountUseCase useCase;

	@BeforeEach
	void setUp() {
		persistencePort = mock(IAccountAuthenticationPersistencePort.class);
		passwordHasherPort = mock(IPasswordHasherPort.class);
		tokenProviderPort = mock(ITokenProviderPort.class);
		useCase = new AuthenticateAccountUseCase(
				persistencePort,
				passwordHasherPort,
				tokenProviderPort,
				5,
				Duration.ofMinutes(15),
				Duration.ofHours(1));
	}

	@Test
	void authenticatesAnActiveAccountAndPersistsTheSession() {
		AccountAuthenticationData account = account(AccountStatus.ACTIVE, NO_FAILED_ATTEMPTS);
		IssuedTokens tokens = IamTestData.issuedTokens();
		when(persistencePort.findByEmail(EMAIL)).thenReturn(Option.of(account));
		when(passwordHasherPort.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
		when(tokenProviderPort.issue(argThat(identity -> PERSON_ID.equals(identity.personId())
				&& ACCOUNT_ID.equals(identity.userAccountId()) && EMAIL.equals(identity.email())), any()))
				.thenReturn(tokens);

		AuthenticationResult result = useCase.authenticate(command());

		assertThat(result.accessToken()).isEqualTo("access-token");
		assertThat(result.refreshToken()).isEqualTo("refresh-token");
		assertThat(result.tokenType()).isEqualTo("Bearer");
		assertThat(result.expiresIn()).isEqualTo(900L);
		assertThat(result.status()).isEqualTo(AccountStatus.ACTIVE);
		verify(persistencePort).recordSuccessfulAuthentication(argThat(
				session -> session.sessionId().equals(result.sessionId())));
	}

	@Test
	void rejectsAnUnknownEmailWithoutRevealingWhetherItExists() {
		when(persistencePort.findByEmail(EMAIL)).thenReturn(Option.none());

		assertThatThrownBy(() -> useCase.authenticate(command()))
				.isInstanceOf(InvalidCredentialsException.class);
		verify(passwordHasherPort, never()).matches(any(), any());
	}

	@Test
	void rejectsAnAccountThatIsNotActive() {
		when(persistencePort.findByEmail(EMAIL))
				.thenReturn(Option.of(account(AccountStatus.PENDING, NO_FAILED_ATTEMPTS)));

		assertThatThrownBy(() -> useCase.authenticate(command()))
				.isInstanceOf(AccountDisabledException.class);
		verify(passwordHasherPort, never()).matches(any(), any());
	}

	@Test
	void recordsAnIncorrectPasswordWithoutLockingTheAccountBelowTheLimit() {
		Short firstFailedAttempt = 1;
		when(persistencePort.findByEmail(EMAIL))
				.thenReturn(Option.of(account(AccountStatus.ACTIVE, NO_FAILED_ATTEMPTS)));
		when(passwordHasherPort.matches(PASSWORD, PASSWORD_HASH)).thenReturn(false);

		assertThatThrownBy(() -> useCase.authenticate(command()))
				.isInstanceOf(InvalidCredentialsException.class);
		verify(persistencePort).recordFailedAttempt(eq(ACCOUNT_ID), eq(firstFailedAttempt), eq(Option.none()), any());
		verify(persistencePort, never()).recordSuccessfulAuthentication(any());
	}

	@Test
	void locksTheAccountWhenTheMaximumFailedAttemptsIsReached() {
		Short previousFailedAttempts = 4;
		Short expectedFailedAttempts = 5;
		when(persistencePort.findByEmail(EMAIL))
				.thenReturn(Option.of(account(AccountStatus.ACTIVE, previousFailedAttempts)));
		when(passwordHasherPort.matches(PASSWORD, PASSWORD_HASH)).thenReturn(false);

		assertThatThrownBy(() -> useCase.authenticate(command()))
				.isInstanceOf(AccountLockedException.class);
		verify(persistencePort).recordFailedAttempt(eq(ACCOUNT_ID), eq(expectedFailedAttempts),
				argThat(Option::isDefined), any());
		verify(persistencePort, never()).recordSuccessfulAuthentication(any());
	}

	private AuthenticateAccountCommand command() {
		return IamTestData.loginCommand(EMAIL, PASSWORD);
	}

	private AccountAuthenticationData account(AccountStatus status, Short failedAttempts) {
		return IamTestData.authenticationData(PERSON_ID, ACCOUNT_ID, EMAIL, status, PASSWORD_HASH, failedAttempts);
	}
}
