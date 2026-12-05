package com.win_amateur_back.iam.infrastructure.in.http.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.win_amateur_back.iam.infrastructure.util.IamFieldLimits;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshSessionRequest(
        @NotBlank @Size(max = IamFieldLimits.REFRESH_TOKEN_LENGTH)
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String refreshToken) {
}
