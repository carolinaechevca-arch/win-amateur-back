package com.win_amateur_back.iam.application.usecase;

import com.win_amateur_back.iam.application.factory.AccountRegistrationFactory;
import com.win_amateur_back.iam.application.port.in.IRegisterAccountServicePort;
import com.win_amateur_back.iam.application.port.out.IAccountRegistrationPersistencePort;
import com.win_amateur_back.iam.application.port.out.IRegistrationActivationNotifier;
import com.win_amateur_back.iam.domain.command.RegisterAccountCommand;
import com.win_amateur_back.iam.domain.exception.DocumentAlreadyExistsException;
import com.win_amateur_back.iam.domain.exception.EmailAlreadyExistsException;
import com.win_amateur_back.iam.domain.result.RegistrationResult;
import com.win_amateur_back.iam.domain.service.IdentityDocumentPolicyService;
import com.win_amateur_back.iam.domain.service.PasswordPolicyService;
import io.vavr.control.Either;
import io.vavr.control.Option;
import lombok.RequiredArgsConstructor;

import java.util.function.Function;

@RequiredArgsConstructor
public class RegisterAccountUseCase implements IRegisterAccountServicePort {

    private final IAccountRegistrationPersistencePort accountRegistrationPersistencePort;
    private final AccountRegistrationFactory registrationFactory;
    private final IdentityDocumentPolicyService identityDocumentPolicyService;
    private final PasswordPolicyService passwordPolicyService;
    private final Option<IRegistrationActivationNotifier> activationNotifier;

    @Override
    public RegistrationResult register(RegisterAccountCommand command) {
        return identityDocumentPolicyService.validate(command.documentType())
                .flatMap(ignored -> passwordPolicyService.validate(command.password()))
                .flatMap(ignored -> checkDocumentAvailability(command))
                .flatMap(this::checkEmailAvailability)
                .map(registrationFactory::create)
                .peek(accountRegistrationPersistencePort::save)
                .map(registrationFactory::toResult)
                .peek(result -> activationNotifier.peek(notifier -> notifier.notifyRegistered(result.email())))
                .getOrElseThrow(Function.identity());
    }

    private Either<RuntimeException, RegisterAccountCommand> checkDocumentAvailability(RegisterAccountCommand command) {
        Boolean documentAlreadyExists = accountRegistrationPersistencePort.existsActiveByDocument(
                command.documentType(),
                command.documentNumber());

        return Option.when(Boolean.FALSE.equals(documentAlreadyExists), command)
                .toEither(DocumentAlreadyExistsException::new);
    }

    private Either<RuntimeException, RegisterAccountCommand> checkEmailAvailability(RegisterAccountCommand command) {
        Boolean emailAlreadyExists = accountRegistrationPersistencePort.existsActiveByEmail(command.email());
        return Option.when(Boolean.FALSE.equals(emailAlreadyExists), command)
                .toEither(EmailAlreadyExistsException::new);
    }
}
