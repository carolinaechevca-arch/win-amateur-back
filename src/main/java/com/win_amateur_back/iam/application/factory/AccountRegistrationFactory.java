package com.win_amateur_back.iam.application.factory;

import com.win_amateur_back.iam.application.port.out.IPasswordHasherPort;
import com.win_amateur_back.iam.domain.command.RegisterAccountCommand;
import com.win_amateur_back.iam.domain.enums.AccountStatus;
import com.win_amateur_back.iam.domain.enums.IdentityStatus;
import com.win_amateur_back.iam.domain.model.NewAccountRegistration;
import com.win_amateur_back.iam.domain.result.RegistrationResult;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class AccountRegistrationFactory {

    private final Clock clock;
    private final IPasswordHasherPort passwordHasherPort;

    public NewAccountRegistration create(RegisterAccountCommand command) {
        LocalDateTime registrationTime = LocalDateTime.now(clock);
        return NewAccountRegistration.builder()
                .personId(UUID.randomUUID())
                .userAccountId(UUID.randomUUID())
                .firstName(command.firstName())
                .middleName(command.middleName())
                .firstSurname(command.firstSurname())
                .secondSurname(command.secondSurname())
                .documentType(command.documentType())
                .documentNumber(command.documentNumber())
                .birthDate(command.birthDate())
                .email(command.email())
                .identityStatus(IdentityStatus.ACTIVE)
                .accountStatus(AccountStatus.PENDING)
                .passwordHash(passwordHasherPort.hash(command.password()))
                .createdAt(registrationTime)
                .build();
    }

    public RegistrationResult toResult(NewAccountRegistration registration) {
        return RegistrationResult.builder()
                .personId(registration.personId())
                .userAccountId(registration.userAccountId())
                .email(registration.email())
                .status(registration.accountStatus())
                .createdAt(registration.createdAt())
                .build();
    }
}
