package com.win_amateur_back.iam.infrastructure.in.http.mapper;

import java.util.Locale;

import com.win_amateur_back.iam.domain.command.ConfirmAccountActivationCommand;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.ConfirmAccountActivationRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.AccountActivationResponse;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.ApiResponse;

public class AccountActivationMapper {
    public String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public ConfirmAccountActivationCommand toCommand(ConfirmAccountActivationRequest request) {
        return ConfirmAccountActivationCommand.builder()
                .email(normalizeEmail(request.email()))
                .code(request.code())
                .build();
    }

    public ApiResponse<AccountActivationResponse> toResponse(String status) {
        return ApiResponse.<AccountActivationResponse>builder()
                .data(AccountActivationResponse.builder().status(status).build())
                .build();
    }
}
