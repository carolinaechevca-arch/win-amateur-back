package com.win_amateur_back.iam.infrastructure.in.http.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.win_amateur_back.iam.infrastructure.util.HttpConstants;
import com.win_amateur_back.iam.application.port.in.IAuthenticateAccountServicePort;
import com.win_amateur_back.iam.application.port.in.IManageSessionServicePort;
import com.win_amateur_back.iam.domain.model.SessionPrincipal;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.AuthenticationRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.RefreshSessionRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.AuthenticationResponse;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.AuthenticationMapper;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.ApiErrorMapper;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.SessionPrincipalMapper;
import com.win_amateur_back.iam.infrastructure.util.ApiErrorConstants;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(HttpConstants.AUTH_PATH)
@RequiredArgsConstructor
public class AuthenticationController {
	private final IAuthenticateAccountServicePort authenticationService;
	private final IManageSessionServicePort sessions;
	private final AuthenticationMapper authenticationMapper;

	@PostMapping(HttpConstants.LOGIN_SUBPATH)
	public ResponseEntity<AuthenticationResponse> authenticate(
			@Valid @RequestBody AuthenticationRequest request) {
		return ResponseEntity.ok(authenticationMapper.toResponse(
				authenticationService.authenticate(authenticationMapper.toCommand(request))));
	}

	@PostMapping(HttpConstants.REFRESH_SUBPATH)
	public ResponseEntity<?> refresh(@Valid @RequestBody RefreshSessionRequest request) {
		return sessions.refresh(request.refreshToken()).fold(
				error -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiErrorMapper.toResponse(
						ApiErrorConstants.INVALID_REFRESH_TOKEN, ApiErrorConstants.INVALID_REFRESH_TOKEN_MESSAGE,
						Map.of(), LocalDateTime.now())),
				result -> ResponseEntity.ok().cacheControl(CacheControl.noStore())
						.body(authenticationMapper.toRefreshResponse(result)));
	}

	@PostMapping(HttpConstants.LOGOUT_SUBPATH)
	public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
		SessionPrincipal principal = SessionPrincipalMapper.fromJwt(jwt)
				.getOrElseThrow(() -> new BadCredentialsException(ApiErrorConstants.AUTHENTICATION_REQUIRED_MESSAGE));
		sessions.logout(principal);
		return ResponseEntity.noContent().build();
	}
}
