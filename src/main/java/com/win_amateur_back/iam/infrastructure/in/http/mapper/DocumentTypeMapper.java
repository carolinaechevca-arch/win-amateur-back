package com.win_amateur_back.iam.infrastructure.in.http.mapper;

import java.util.Arrays;
import java.util.List;

import com.win_amateur_back.iam.domain.enums.DocumentType;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.DocumentTypeResponse;

public class DocumentTypeMapper {

	public List<DocumentTypeResponse> toResponses() {
		return Arrays.stream(DocumentType.values())
				.map(this::toResponse)
				.toList();
	}

	private DocumentTypeResponse toResponse(DocumentType documentType) {
		return DocumentTypeResponse.builder()
				.code(documentType.code())
				.name(documentType.displayName())
				.build();
	}
}
