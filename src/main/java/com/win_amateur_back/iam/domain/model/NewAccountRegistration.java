package com.win_amateur_back.iam.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import lombok.Builder;

@Builder
public record NewAccountRegistration(
		UUID personId,
		UUID userAccountId,
		String firstName,
		String middleName,
		String firstSurname,
		String secondSurname,
		String documentType,
		String documentNumber,
		LocalDate birthDate,
		String email,
		IdentityStatus identityStatus,
		AccountStatus accountStatus,
		String passwordHash,
		LocalDateTime createdAt) {
}
