package com.win_amateur_back.iam.infrastructure.out.persistence.repository;

import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.infrastructure.out.persistence.entity.UserAccountEntity;
import jakarta.persistence.LockModeType;

public interface UserAccountJpaRepository extends JpaRepository<UserAccountEntity, UUID> {
	Optional<UserAccountEntity> findByPersonId(UUID personId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<UserAccountEntity> findByPersonIdAndStatus(UUID personId, AccountStatus status);

	Boolean existsByPersonIdAndStatusNot(UUID personId, AccountStatus status);
}
