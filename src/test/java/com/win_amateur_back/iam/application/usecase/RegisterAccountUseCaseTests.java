package com.win_amateur_back.iam.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.win_amateur_back.iam.application.factory.AccountRegistrationFactory;
import com.win_amateur_back.iam.application.port.out.IAccountRegistrationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IPasswordHasherPort;
import com.win_amateur_back.iam.domain.command.RegisterAccountCommand;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.domain.exception.DocumentAlreadyExistsException;
import com.win_amateur_back.iam.domain.exception.EmailAlreadyExistsException;
import com.win_amateur_back.iam.domain.exception.PasswordPolicyViolationException;
import com.win_amateur_back.iam.domain.model.NewAccountRegistration;
import com.win_amateur_back.iam.domain.result.RegistrationResult;
import com.win_amateur_back.iam.domain.service.IdentityDocumentPolicyService;
import com.win_amateur_back.iam.domain.service.PasswordPolicyService;
import com.win_amateur_back.iam.testsupport.IamTestData;

import io.vavr.control.Option;

class RegisterAccountUseCaseTests {
	private static final String EMAIL = "ana@example.com";
	private static final String PASSWORD = "StrongPassword1!";
	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-02T20:00:00Z"), ZoneId.of("America/Bogota"));

	private final IAccountRegistrationPersistencePort persistencePort = mock(IAccountRegistrationPersistencePort.class);
	private final IPasswordHasherPort passwordHasherPort = mock(IPasswordHasherPort.class);
	private final RegisterAccountUseCase useCase = new RegisterAccountUseCase(
			persistencePort,
			new AccountRegistrationFactory(CLOCK, passwordHasherPort),
			new IdentityDocumentPolicyService(Set.of("CC")),
			PasswordPolicyService.withLimits(8, 72),
			Option.none());

	@Test
	void savesTheRegistrationAndReturnsItsIdentifiersAndInitialStatus() {
		when(passwordHasherPort.hash(PASSWORD)).thenReturn("encoded-password");

		RegistrationResult result = useCase.register(command(PASSWORD));

		ArgumentCaptor<NewAccountRegistration> captor = ArgumentCaptor.forClass(NewAccountRegistration.class);
		verify(persistencePort).save(captor.capture());
		NewAccountRegistration saved = captor.getValue();
		assertThat(saved.personId()).isNotNull().isEqualTo(result.personId());
		assertThat(saved.userAccountId()).isNotNull().isEqualTo(result.userAccountId());
		assertThat(saved.email()).isEqualTo(EMAIL).isEqualTo(result.email());
		assertThat(saved.createdAt()).isEqualTo(LocalDateTime.of(2026, 12, 2, 15, 0)).isEqualTo(result.createdAt());
		assertThat(saved.identityStatus()).isEqualTo(IdentityStatus.ACTIVE);
		assertThat(saved.accountStatus()).isEqualTo(AccountStatus.PENDING).isEqualTo(result.status());
		assertThat(saved.passwordHash()).isEqualTo("encoded-password");
	}

	@Test
	void rejectsDuplicateDocumentByTypeAndNumberBeforeHashing() {
		when(persistencePort.existsActiveByDocument("CC", "00123456")).thenReturn(true);

		assertThatThrownBy(() -> useCase.register(command(PASSWORD))).isInstanceOf(DocumentAlreadyExistsException.class);

		verify(persistencePort, never()).existsActiveByEmail(any());
		verifyNoInteractions(passwordHasherPort);
	}

	@Test
	void rejectsDuplicateEmailBeforeHashingThePassword() {
		when(persistencePort.existsActiveByEmail(EMAIL)).thenReturn(true);

		assertThatThrownBy(() -> useCase.register(command(PASSWORD))).isInstanceOf(EmailAlreadyExistsException.class);

		verifyNoInteractions(passwordHasherPort);
	}

	@Test
	void rejectsAnInvalidPasswordBeforeCheckingAvailabilityOrHashing() {
		assertThatThrownBy(() -> useCase.register(command("short")))
				.isInstanceOf(PasswordPolicyViolationException.class);

		verifyNoInteractions(persistencePort, passwordHasherPort);
	}

	private RegisterAccountCommand command(String password) {
		return IamTestData.registrationCommand(EMAIL, password);
	}
}
