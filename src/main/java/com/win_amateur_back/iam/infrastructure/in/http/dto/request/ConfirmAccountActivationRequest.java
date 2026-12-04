package com.win_amateur_back.iam.infrastructure.in.http.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.win_amateur_back.iam.infrastructure.util.ActivationConstants;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ConfirmAccountActivationRequest(
        @NotBlank @Email @Size(max = IamFieldLimits.EMAIL_LENGTH) String email,
        @NotBlank @Pattern(regexp = ActivationConstants.CODE_PATTERN)
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String code) {
}
