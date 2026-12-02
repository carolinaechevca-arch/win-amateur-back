package com.win_amateur_back.iam.domain.exception;

import com.win_amateur_back.iam.domain.util.DomainMessages;

public class DocumentAlreadyExistsException extends RuntimeException {

	public DocumentAlreadyExistsException() {
		super(DomainMessages.DOCUMENT_ALREADY_EXISTS);
	}
}
