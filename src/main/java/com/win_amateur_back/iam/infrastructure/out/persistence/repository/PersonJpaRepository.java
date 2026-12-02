package com.win_amateur_back.iam.infrastructure.out.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.PersonEntity;

public interface PersonJpaRepository extends JpaRepository<PersonEntity, UUID> {
	Optional<PersonEntity> findByEmailIgnoreCase(String email);

	Optional<PersonEntity> findByEmailIgnoreCaseAndIdentityStatus(String email, IdentityStatus identityStatus);

	Boolean existsByDocumentTypeAndDocumentNumberAndIdentityStatus(
			String documentType,
			String documentNumber,
			IdentityStatus identityStatus);
}
