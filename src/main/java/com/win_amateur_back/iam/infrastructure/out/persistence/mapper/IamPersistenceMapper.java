package com.win_amateur_back.iam.infrastructure.out.persistence.mapper;

import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.model.AuthenticationSuccess;
import com.win_amateur_back.iam.domain.model.NewAccountRegistration;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.PersonEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserCredentialEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserSessionEntity;

public class IamPersistenceMapper {

	public PersonEntity toPersonEntity(NewAccountRegistration registration) {
		return PersonEntity.builder()
				.personId(registration.personId())
				.firstName(registration.firstName())
				.middleName(registration.middleName())
				.firstSurname(registration.firstSurname())
				.secondSurname(registration.secondSurname())
				.documentType(registration.documentType())
				.documentNumber(registration.documentNumber())
				.birthDate(registration.birthDate())
				.email(registration.email())
				.identityStatus(registration.identityStatus())
				.createdAt(registration.createdAt())
				.updatedAt(registration.createdAt())
				.build();
	}

	public UserAccountEntity toUserAccountEntity(NewAccountRegistration registration) {
		return UserAccountEntity.builder()
				.userAccountId(registration.userAccountId())
				.personId(registration.personId())
				.status(registration.accountStatus())
				.createdAt(registration.createdAt())
				.updatedAt(registration.createdAt())
				.build();
	}

	public UserCredentialEntity toUserCredentialEntity(NewAccountRegistration registration) {
		return UserCredentialEntity.builder()
				.userAccountId(registration.userAccountId())
				.passwordHash(registration.passwordHash())
				.passwordChangedAt(registration.createdAt())
				.createdAt(registration.createdAt())
				.updatedAt(registration.createdAt())
				.build();
	}

	public AccountAuthenticationData toAuthenticationData(
			PersonEntity person, UserAccountEntity account, UserCredentialEntity credential) {
		return AccountAuthenticationData.builder()
				.personId(person.getPersonId())
				.userAccountId(account.getUserAccountId())
				.email(person.getEmail())
				.status(account.getStatus())
				.passwordHash(credential.getPasswordHash())
				.failedAttempts(credential.getFailedAttempts())
				.lockedUntil(credential.getLockedUntil())
				.credentialUpdatedAt(credential.getUpdatedAt())
				.build();
	}

	public UserSessionEntity toUserSessionEntity(AuthenticationSuccess session) {
		return UserSessionEntity.builder()
				.sessionId(session.sessionId())
				.userAccountId(session.userAccountId())
				.refreshTokenHash(session.refreshTokenHash())
				.deviceId(session.deviceId())
				.expiresAt(session.refreshTokenExpiresAt())
				.createdAt(session.authenticatedAt())
				.build();
	}
}
