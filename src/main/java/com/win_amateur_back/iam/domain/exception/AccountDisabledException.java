package com.win_amateur_back.iam.domain.exception;

import com.win_amateur_back.iam.domain.util.DomainMessages;

public class AccountDisabledException extends RuntimeException {
	public AccountDisabledException() {
		super(DomainMessages.ACCOUNT_DISABLED);
	}
}
