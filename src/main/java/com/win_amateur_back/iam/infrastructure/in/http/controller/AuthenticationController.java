package com.win_amateur_back.iam.infrastructure.in.http.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.win_amateur_back.iam.infrastructure.util.HttpConstants;
import com.win_amateur_back.iam.application.port.in.IAuthenticateAccountServicePort;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.AuthenticationRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.AuthenticationResponse;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AuthenticationMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(HttpConstants.AUTH_PATH)
@RequiredArgsConstructor
public class AuthenticationController {
	private final IAuthenticateAccountServicePort authenticationService;
	private final AuthenticationMapper authenticationMapper;

	@PostMapping(HttpConstants.LOGIN_SUBPATH)
	public ResponseEntity<AuthenticationResponse> authenticate(
			@Valid @RequestBody AuthenticationRequest request) {
		return ResponseEntity.ok(authenticationMapper.toResponse(
				authenticationService.authenticate(authenticationMapper.toCommand(request))));
	}
}
