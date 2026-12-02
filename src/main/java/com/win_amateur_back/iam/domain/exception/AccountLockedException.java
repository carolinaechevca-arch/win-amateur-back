package com.win_amateur_back.iam.domain.exception;

import com.win_amateur_back.iam.domain.util.DomainMessages;

public class AccountLockedException extends RuntimeException {
	public AccountLockedException() {
		super(DomainMessages.ACCOUNT_LOCKED);
	}
}
