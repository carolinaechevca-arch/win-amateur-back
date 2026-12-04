package com.win_amateur_back.iam.infrastructure.out.persistence.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.infrastructure.util.IamDatabaseConstants;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = IamDatabaseConstants.PERSONS_TABLE, schema = IamDatabaseConstants.IAM_SCHEMA)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PersonEntity {

	@Id
	@Column(name = IamDatabaseConstants.PERSON_ID, nullable = false, updatable = false)
	private UUID personId;

	@Column(name = IamDatabaseConstants.FIRST_NAME, nullable = false, length = IamFieldLimits.PERSON_NAME_LENGTH)
	private String firstName;

	@Column(name = IamDatabaseConstants.MIDDLE_NAME, length = IamFieldLimits.PERSON_NAME_LENGTH)
	private String middleName;

	@Column(name = IamDatabaseConstants.FIRST_SURNAME, nullable = false, length = IamFieldLimits.PERSON_NAME_LENGTH)
	private String firstSurname;

	@Column(name = IamDatabaseConstants.SECOND_SURNAME, length = IamFieldLimits.PERSON_NAME_LENGTH)
	private String secondSurname;

	@Column(name = IamDatabaseConstants.DOCUMENT_TYPE, nullable = false, length = IamFieldLimits.DOCUMENT_TYPE_LENGTH)
	private String documentType;

	@Column(name = IamDatabaseConstants.DOCUMENT_NUMBER, nullable = false, length = IamFieldLimits.DOCUMENT_NUMBER_LENGTH)
	private String documentNumber;

	@Column(name = IamDatabaseConstants.BIRTH_DATE)
	private LocalDate birthDate;

	@Column(name = IamDatabaseConstants.EMAIL, length = IamFieldLimits.EMAIL_LENGTH)
	private String email;

	@Column(name = IamDatabaseConstants.EMAIL_VERIFIED_AT)
	private LocalDateTime emailVerifiedAt;

	@Column(name = IamDatabaseConstants.PHONE, length = IamFieldLimits.PHONE_LENGTH)
	private String phone;

	@Column(name = IamDatabaseConstants.IDENTITY_STATUS, nullable = false, length = IamFieldLimits.IDENTITY_STATUS_LENGTH)
	@Enumerated(EnumType.STRING)
	private IdentityStatus identityStatus;

	@Column(name = IamDatabaseConstants.CREATED_AT, nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = IamDatabaseConstants.UPDATED_AT, nullable = false)
	private LocalDateTime updatedAt;

	public void verifyEmail(LocalDateTime verifiedAt) {
		emailVerifiedAt = verifiedAt;
		updatedAt = verifiedAt;
	}
}
