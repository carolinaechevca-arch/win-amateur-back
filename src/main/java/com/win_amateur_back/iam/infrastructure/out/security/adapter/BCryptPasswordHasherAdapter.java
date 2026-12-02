package com.win_amateur_back.iam.infrastructure.out.security.adapter;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.win_amateur_back.iam.application.port.out.IPasswordHasherPort;

public class BCryptPasswordHasherAdapter implements IPasswordHasherPort {

	private final PasswordEncoder passwordEncoder;

	public BCryptPasswordHasherAdapter(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public String hash(String rawPassword) {
		return passwordEncoder.encode(rawPassword);
	}

	@Override
	public Boolean matches(String rawPassword, String passwordHash) {
		return passwordEncoder.matches(rawPassword, passwordHash);
	}
}
