package com.win_amateur_back.iam.infrastructure.in.http.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.win_amateur_back.iam.application.port.in.IAccountActivationServicePort;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.ConfirmAccountActivationRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.RequestActivationCodeRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.AccountActivationResponse;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.ApiResponse;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AccountActivationMapper;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.ApiErrorMapper;
import com.win_amateur_back.iam.infrastructure.util.ActivationConstants;
import com.win_amateur_back.iam.infrastructure.util.HttpConstants;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(HttpConstants.ACTIVATIONS_PATH)
@ConditionalOnProperty(name = ActivationConstants.ENABLED, havingValue = ActivationConstants.ENABLED_VALUE)
@RequiredArgsConstructor
public class AccountActivationController {
    private final IAccountActivationServicePort activationService;
    private final AccountActivationMapper activationMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<AccountActivationResponse>> requestCode(
            @Valid @RequestBody RequestActivationCodeRequest request) {
        activationService.requestCode(activationMapper.normalizeEmail(request.email()));
        return ResponseEntity.accepted().body(activationMapper.toResponse(ActivationConstants.EMAIL_REQUESTED));
    }

    @PostMapping(HttpConstants.ACTIVATION_CONFIRM_SUBPATH)
    public ResponseEntity<?> confirm(@Valid @RequestBody ConfirmAccountActivationRequest request) {
        return activationService.confirm(activationMapper.toCommand(request)).fold(
                error -> ResponseEntity.badRequest().body(ApiErrorMapper.toResponse(
                        ActivationConstants.INVALID_CODE, ActivationConstants.INVALID_CODE_MESSAGE,
                        Map.of(), LocalDateTime.now())),
                result -> ResponseEntity.ok(activationMapper.toResponse(ActivationConstants.ACCOUNT_ACTIVATED)));
    }
}
