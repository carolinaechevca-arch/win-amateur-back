package com.win_amateur_back.iam.infrastructure.out.persistence.repository;

import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;

public interface UserAccountJpaRepository extends JpaRepository<UserAccountEntity, UUID> {
	Optional<UserAccountEntity> findByPersonId(UUID personId);

	Boolean existsByPersonIdAndStatusNot(UUID personId, AccountStatus status);
}
