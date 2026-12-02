package com.win_amateur_back.iam.domain.exception;

import com.win_amateur_back.iam.domain.util.DomainMessages;

public class InvalidCredentialsException extends RuntimeException {
	public InvalidCredentialsException() {
		super(DomainMessages.INVALID_CREDENTIALS);
	}
}
