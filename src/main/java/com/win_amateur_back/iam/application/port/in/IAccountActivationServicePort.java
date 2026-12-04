package com.win_amateur_back.iam.application.port.in;

import com.win_amateur_back.iam.domain.command.ConfirmAccountActivationCommand;
import com.win_amateur_back.iam.domain.exception.ActivationError;
import com.win_amateur_back.iam.domain.result.ActivationResult;

import io.vavr.control.Either;

public interface IAccountActivationServicePort {

    void requestCode(String email);

    Either<ActivationError, ActivationResult> confirm(ConfirmAccountActivationCommand command);
}
