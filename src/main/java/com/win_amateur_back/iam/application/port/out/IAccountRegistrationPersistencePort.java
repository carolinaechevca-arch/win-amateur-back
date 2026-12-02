package com.win_amateur_back.iam.application.port.out;

import com.win_amateur_back.iam.domain.model.NewAccountRegistration;

public interface IAccountRegistrationPersistencePort {

    Boolean existsActiveByDocument(String documentType, String documentNumber);

    Boolean existsActiveByEmail(String email);

    void save(NewAccountRegistration registration);
}
