package com.win_amateur_back.iam.infrastructure.in.http.dto.request;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

public record AccountRegistrationRequest(
		@NotBlank @Size(max = IamFieldLimits.PERSON_NAME_LENGTH) String firstName,
		@Size(max = IamFieldLimits.PERSON_NAME_LENGTH) String middleName,
		@NotBlank @Size(max = IamFieldLimits.PERSON_NAME_LENGTH) String firstSurname,
		@Size(max = IamFieldLimits.PERSON_NAME_LENGTH) String secondSurname,
		@NotBlank @Size(max = IamFieldLimits.DOCUMENT_TYPE_LENGTH) String documentType,
		@NotBlank @Size(max = IamFieldLimits.DOCUMENT_NUMBER_LENGTH) String documentNumber,
		LocalDate birthDate,
		@NotBlank @Email @Size(max = IamFieldLimits.EMAIL_LENGTH) String email,
		@NotBlank @Size(max = IamFieldLimits.USERNAME_LENGTH) String username,
		@NotNull @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password) {
}
