package com.win_amateur_back.iam.infrastructure.out.persistence.adapter;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.application.port.out.IAccountRegistrationPersistencePort;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.domain.exception.DocumentAlreadyExistsException;
import com.win_amateur_back.iam.domain.exception.EmailAlreadyExistsException;
import com.win_amateur_back.iam.domain.model.NewAccountRegistration;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.PersonEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserCredentialEntity;
import com.win_amateur_back.iam.infrastructure.out.persistence.mapper.IamPersistenceMapper;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.PersonJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserAccountJpaRepository;
import com.win_amateur_back.iam.infrastructure.out.persistence.repository.UserCredentialJpaRepository;

import io.vavr.control.Option;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JpaAccountRegistrationAdapter implements IAccountRegistrationPersistencePort {

	private final PersonJpaRepository personJpaRepository;
	private final UserAccountJpaRepository userAccountJpaRepository;
	private final UserCredentialJpaRepository userCredentialJpaRepository;
	private final IamPersistenceMapper persistenceMapper;

	@Override
	public Boolean existsActiveByDocument(String documentType, String documentNumber) {
		return personJpaRepository.existsByDocumentTypeAndDocumentNumberAndIdentityStatus(
				documentType,
				documentNumber,
				IdentityStatus.ACTIVE);
	}

	@Override
	public Boolean existsActiveByEmail(String email) {
		return personJpaRepository.findByEmailIgnoreCaseAndIdentityStatus(email, IdentityStatus.ACTIVE)
				.map(PersonEntity::getPersonId)
				.map(personId -> userAccountJpaRepository.existsByPersonIdAndStatusNot(
						personId,
						AccountStatus.CLOSED))
				.orElse(false);
	}

	@Override
	@Transactional
	public void save(NewAccountRegistration registration) {
		PersonEntity person = persistenceMapper.toPersonEntity(registration);
		UserAccountEntity account = persistenceMapper.toUserAccountEntity(registration);
		UserCredentialEntity credential = persistenceMapper.toUserCredentialEntity(registration);

		Try.run(() -> {
			personJpaRepository.saveAndFlush(person);
			userAccountJpaRepository.saveAndFlush(account);
			userCredentialJpaRepository.saveAndFlush(credential);
		}).recoverWith(DataIntegrityViolationException.class,
				exception -> Try.failure(translateConstraintViolation(exception)))
				.get();
	}

	private RuntimeException translateConstraintViolation(DataIntegrityViolationException exception) {
		return Option.of(exception.getMostSpecificCause().getMessage())
				.map(message -> message.toLowerCase(Locale.ROOT))
				.filter(message -> message.contains(IamDatabaseConstants.EMAIL))
				.<RuntimeException>map(message -> new EmailAlreadyExistsException())
				.getOrElse(DocumentAlreadyExistsException::new);
	}
}
