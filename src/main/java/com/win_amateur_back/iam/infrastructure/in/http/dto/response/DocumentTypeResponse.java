package com.win_amateur_back.iam.infrastructure.in.http.dto.response;

import lombok.Builder;

@Builder
public record DocumentTypeResponse(
		String code,
		String name) {
}
