package com.win_amateur_back.iam.testsupport;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

import com.win_amateur_back.iam.domain.command.AuthenticateAccountCommand;
import com.win_amateur_back.iam.domain.command.ConfirmAccountActivationCommand;
import com.win_amateur_back.iam.domain.command.RegisterAccountCommand;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.model.ActivationAccount;
import com.win_amateur_back.iam.domain.model.ActivationToken;
import com.win_amateur_back.iam.domain.result.IssuedTokens;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IamTestData {

	public static ConfirmAccountActivationCommand confirmActivation(String email, String code) {
		return ConfirmAccountActivationCommand.builder().email(email).code(code).build();
	}

	public static ActivationAccount activationAccount(UUID person, UUID account, String email, Short failures) {
		return ActivationAccount.builder().personId(person).accountId(account).email(email).failedAttempts(failures).build();
	}

	public static ActivationToken activationToken(UUID id, UUID person, Instant issuedAt, Instant expiresAt) {
		return ActivationToken.builder().id(id).personId(person).hash("test-fingerprint")
				.createdAt(issuedAt).expiresAt(expiresAt).build();
	}

	public static RegisterAccountCommand registrationCommand(String email, String password) {
		return RegisterAccountCommand.builder()
				.firstName("Ana")
				.firstSurname("Ruiz")
				.documentType("CC")
				.documentNumber("00123456")
				.email(email)
				.password(password)
				.build();
	}

	public static AuthenticateAccountCommand loginCommand(String email, String password) {
		return AuthenticateAccountCommand.builder()
				.email(email)
				.password(password)
				.deviceId("test-device")
				.build();
	}

	public static AccountAuthenticationData authenticationData(
			UUID personId, UUID accountId, String email, AccountStatus status, String passwordHash, Short failedAttempts) {
		return AccountAuthenticationData.builder()
				.personId(personId)
				.userAccountId(accountId)
				.email(email)
				.status(status)
				.passwordHash(passwordHash)
				.failedAttempts(failedAttempts)
				.credentialUpdatedAt(LocalDateTime.now().minusMinutes(1))
				.build();
	}

	public static IssuedTokens issuedTokens() {
		return IssuedTokens.builder()
				.accessToken("access-token")
				.refreshToken("refresh-token")
				.refreshTokenHash("refresh-hash")
				.accessTokenValiditySeconds(900L)
				.refreshTokenExpiresAt(LocalDateTime.now().plusDays(30))
				.build();
	}
}
