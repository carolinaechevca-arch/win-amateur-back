package com.win_amateur_back.iam.application.port.out;

@FunctionalInterface
public interface IRegistrationActivationNotifier {
    void notifyRegistered(String email);
}
