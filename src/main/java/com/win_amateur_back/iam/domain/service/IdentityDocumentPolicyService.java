package com.win_amateur_back.iam.domain.service;

import java.util.Locale;
import java.util.Set;

import com.win_amateur_back.iam.domain.exception.UnsupportedDocumentTypeException;
import com.win_amateur_back.iam.domain.util.DocumentTypeConstants;

import io.vavr.control.Either;
import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class IdentityDocumentPolicyService {

	private final Set<String> supportedDocumentTypes;

	public Either<RuntimeException, Boolean> validate(String documentType) {
		String normalizedDocumentType = Option.of(documentType)
				.map(String::strip)
				.map(value -> value.toUpperCase(Locale.ROOT))
				.getOrElse(DocumentTypeConstants.EMPTY_DOCUMENT_CODE);

		return Option.when(supportedDocumentTypes.contains(normalizedDocumentType), Boolean.TRUE)
				.toEither(() -> new UnsupportedDocumentTypeException(normalizedDocumentType));
	}
}
