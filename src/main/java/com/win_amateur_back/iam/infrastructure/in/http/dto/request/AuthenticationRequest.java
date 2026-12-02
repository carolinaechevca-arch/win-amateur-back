package com.win_amateur_back.iam.infrastructure.in.http.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

public record AuthenticationRequest(
		@NotBlank @Email @Size(max = IamFieldLimits.EMAIL_LENGTH) String email,
		@NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password,
		@Size(max = IamFieldLimits.DEVICE_ID_LENGTH) String deviceId) {
}
