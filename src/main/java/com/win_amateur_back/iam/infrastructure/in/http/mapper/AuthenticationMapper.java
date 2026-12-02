package com.win_amateur_back.iam.infrastructure.in.http.mapper;

import java.util.Locale;

import com.win_amateur_back.iam.domain.command.AuthenticateAccountCommand;
import com.win_amateur_back.iam.domain.result.AuthenticationResult;
import com.win_amateur_back.iam.infrastructure.in.http.dto.request.AuthenticationRequest;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.AuthenticationResponse;

import io.vavr.control.Option;

public class AuthenticationMapper {
	public AuthenticateAccountCommand toCommand(AuthenticationRequest request) {
		return AuthenticateAccountCommand.builder()
				.email(request.email().strip().toLowerCase(Locale.ROOT))
				.password(request.password())
				.deviceId(Option.of(request.deviceId())
						.map(String::strip)
						.filter(value -> !value.isEmpty())
						.getOrNull())
				.build();
	}

	public AuthenticationResponse toResponse(AuthenticationResult result) {
		return AuthenticationResponse.builder()
				.accessToken(result.accessToken())
				.refreshToken(result.refreshToken())
				.tokenType(result.tokenType())
				.expiresIn(result.expiresIn())
				.sessionId(result.sessionId())
				.personId(result.personId())
				.userAccountId(result.userAccountId())
				.email(result.email())
				.status(result.status().name())
				.build();
	}
}
