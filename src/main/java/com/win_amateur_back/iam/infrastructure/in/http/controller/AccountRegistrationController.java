package com.win_amateur_back.iam.infrastructure.in.http.controller;

import com.win_amateur_back.iam.infrastructure.util.HttpConstants;
import com.win_amateur_back.iam.application.port.in.IRegisterAccountServicePort;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.AccountRegistrationRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.AccountRegistrationResponse;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AccountRegistrationMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(HttpConstants.ACCOUNTS_PATH)
@RequiredArgsConstructor
public class AccountRegistrationController {

    private final IRegisterAccountServicePort registerAccountServicePort;
    private final AccountRegistrationMapper registrationMapper;

    @PostMapping
    public ResponseEntity<AccountRegistrationResponse> register(
            @Valid @RequestBody AccountRegistrationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                registrationMapper.toResponse(
                        registerAccountServicePort.register(
                                registrationMapper.toCommand(request))));
    }
}
