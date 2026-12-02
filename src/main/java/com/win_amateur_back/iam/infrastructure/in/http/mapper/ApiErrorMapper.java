package com.win_amateur_back.iam.infrastructure.in.http.mapper;

import java.time.LocalDateTime;
import java.util.Map;

import com.win_amateur_back.iam.infrastructure.config.exception.response.ApiErrorResponse;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiErrorMapper {

	public static ApiErrorResponse toResponse(
			String code, String message, Map<String, String> fields, LocalDateTime timestamp) {
		return ApiErrorResponse.builder()
				.code(code)
				.message(message)
				.fields(fields)
				.timestamp(timestamp)
				.build();
	}
}
