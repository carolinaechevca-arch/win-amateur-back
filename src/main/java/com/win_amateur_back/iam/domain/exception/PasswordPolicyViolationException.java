package com.win_amateur_back.iam.domain.exception;

public class PasswordPolicyViolationException extends RuntimeException {

	public PasswordPolicyViolationException(String message) {
		super(message);
	}
}
