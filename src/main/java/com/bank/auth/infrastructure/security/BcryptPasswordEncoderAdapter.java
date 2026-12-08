package com.bank.auth.infrastructure.security;

import com.bank.auth.application.port.out.PasswordEncoderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adapts Spring Security's password encoder to the application port.
 */
@Component
@RequiredArgsConstructor
public class BcryptPasswordEncoderAdapter implements PasswordEncoderPort {

	private final PasswordEncoder passwordEncoder;

	/**
	 * Hashes a plain password.
	 *
	 * @param rawPassword plain password
	 * @return the BCrypt hash
	 */
	@Override
	public String encode(String rawPassword) {
		return passwordEncoder.encode(rawPassword);
	}

	/**
	 * Verifies a plain password against a BCrypt hash.
	 *
	 * @param rawPassword plain password
	 * @param encodedPassword stored hash
	 * @return {@code true} when the password matches
	 */
	@Override
	public boolean matches(String rawPassword, String encodedPassword) {
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}
}
