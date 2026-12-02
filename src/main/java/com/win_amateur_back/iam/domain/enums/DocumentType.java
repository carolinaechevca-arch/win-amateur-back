package com.win_amateur_back.iam.domain.enums;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import com.win_amateur_back.iam.domain.util.DocumentTypeConstants;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum DocumentType {

	CC(DocumentTypeConstants.CITIZENSHIP_CARD_LABEL),
	TI(DocumentTypeConstants.IDENTITY_CARD_LABEL),
	CE(DocumentTypeConstants.FOREIGNER_ID_LABEL),
	PASS(DocumentTypeConstants.PASSPORT_LABEL),
	OTRO(DocumentTypeConstants.OTHER_LABEL);

	private final String displayName;

	public String code() {
		return name();
	}

	public String displayName() {
		return displayName;
	}

	public static Optional<DocumentType> fromCode(String value) {
		String normalizedValue = Optional.ofNullable(value)
				.map(String::strip)
				.map(candidate -> candidate.toUpperCase(Locale.ROOT))
				.orElse(DocumentTypeConstants.EMPTY_DOCUMENT_CODE);

		return Arrays.stream(values())
				.filter(documentType -> documentType.code().equals(normalizedValue))
				.findFirst();
	}
}
