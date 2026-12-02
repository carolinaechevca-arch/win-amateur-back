package com.win_amateur_back.iam.domain.exception;

import com.win_amateur_back.iam.domain.util.DomainMessages;

public class UnsupportedDocumentTypeException extends RuntimeException {

	public UnsupportedDocumentTypeException(String documentType) {
		super(DomainMessages.UNSUPPORTED_DOCUMENT_TYPE.formatted(documentType));
	}
}
