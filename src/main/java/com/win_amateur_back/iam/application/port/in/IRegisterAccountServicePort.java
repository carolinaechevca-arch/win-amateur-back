package com.win_amateur_back.iam.application.port.in;

import com.win_amateur_back.iam.domain.command.RegisterAccountCommand;
import com.win_amateur_back.iam.domain.result.RegistrationResult;

public interface IRegisterAccountServicePort {

    RegistrationResult register(RegisterAccountCommand command);
}
