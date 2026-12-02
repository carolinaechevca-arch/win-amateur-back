package com.win_amateur_back.iam.infrastructure.out.persistence.adapter;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.application.port.out.IAccountAuthenticationPersistencePort;
import com.win_amateur_back.iam.domain.model.AccountAuthenticationData;
import com.win_amateur_back.iam.domain.model.AuthenticationSuccess;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserCredentialEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.mapper.IamPersistenceMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.PersonJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserAccountJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserCredentialJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserSessionJpaRepository;

import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JpaAccountAuthenticationAdapter implements IAccountAuthenticationPersistencePort {
	private final PersonJpaRepository personRepository;
	private final UserAccountJpaRepository accountRepository;
	private final UserCredentialJpaRepository credentialRepository;
	private final UserSessionJpaRepository sessionRepository;
	private final IamPersistenceMapper persistenceMapper;

	@Override
	@Transactional(readOnly = true)
	public Option<AccountAuthenticationData> findByEmail(String email) {
		return Option.ofOptional(personRepository.findByEmailIgnoreCase(email)
				.flatMap(person -> accountRepository.findByPersonId(person.getPersonId())
						.flatMap(account -> credentialRepository.findById(account.getUserAccountId())
								.map(credential -> persistenceMapper.toAuthenticationData(person, account, credential)))));
	}

	@Override
	@Transactional
	public void recordFailedAttempt(
			UUID userAccountId,
			Short attempts,
			Option<LocalDateTime> lockedUntil,
			LocalDateTime attemptedAt) {
		UserCredentialEntity credential = credentialRepository.findById(userAccountId)
				.orElseThrow(() -> new IllegalStateException(IamDatabaseConstants.CREDENTIALS_NOT_FOUND));
		credential.recordFailedAttempt(attempts, lockedUntil.getOrNull(), attemptedAt);
	}

	@Override
	@Transactional
	public void recordSuccessfulAuthentication(AuthenticationSuccess success) {
		UserAccountEntity account = accountRepository.findById(success.userAccountId())
				.orElseThrow(() -> new IllegalStateException(IamDatabaseConstants.ACCOUNT_NOT_FOUND_DURING_LOGIN));
		UserCredentialEntity credential = credentialRepository.findById(success.userAccountId())
				.orElseThrow(() -> new IllegalStateException(IamDatabaseConstants.CREDENTIALS_NOT_FOUND_DURING_LOGIN));

		account.recordSuccessfulLogin(success.authenticatedAt());
		credential.recordSuccessfulAuthentication(success.authenticatedAt());
		sessionRepository.save(persistenceMapper.toUserSessionEntity(success));
	}
}
