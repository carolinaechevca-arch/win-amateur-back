package com.win_amateur_back.iam.infrastructure.config.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.win_amateur_back.iam.infrastructure.util.ApiErrorConstants;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.ApiErrorMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

	private final JsonMapper jsonMapper;
	private final BearerTokenAuthenticationEntryPoint authenticationEntryPoint = new BearerTokenAuthenticationEntryPoint();
	private final BearerTokenAccessDeniedHandler accessDeniedHandler = new BearerTokenAccessDeniedHandler();

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
			throws IOException {
		authenticationEntryPoint.commence(request, response, exception);
		writeError(response, ApiErrorConstants.AUTHENTICATION_REQUIRED, ApiErrorConstants.AUTHENTICATION_REQUIRED_MESSAGE);
	}

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
			throws IOException {
		accessDeniedHandler.handle(request, response, exception);
		writeError(response, ApiErrorConstants.ACCESS_DENIED, ApiErrorConstants.ACCESS_DENIED_MESSAGE);
	}

	private void writeError(HttpServletResponse response, String code, String message) throws IOException {
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		jsonMapper.writeValue(response.getOutputStream(),
				ApiErrorMapper.toResponse(code, message, Map.of(), LocalDateTime.now()));
	}
}
