package com.win_amateur_back.iam.application.port.in;

import com.win_amateur_back.iam.domain.command.AuthenticateAccountCommand;
import com.win_amateur_back.iam.domain.result.AuthenticationResult;

public interface IAuthenticateAccountServicePort {

    AuthenticationResult authenticate(AuthenticateAccountCommand command);
}
