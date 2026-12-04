package com.win_amateur_back.iam.infrastructure.in.http.dto.request;

import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestActivationCodeRequest(@NotBlank @Email @Size(max = IamFieldLimits.EMAIL_LENGTH) String email) {
}
