package com.win_amateur_back.iam.application.port.out;

public interface IActivationMailPort {
    void sendCode(String email, String code);
}
