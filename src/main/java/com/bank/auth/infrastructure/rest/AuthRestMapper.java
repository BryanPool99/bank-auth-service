package com.bank.auth.infrastructure.rest;

import com.bank.auth.application.model.AuthResult;
import com.bank.auth.domain.User;
import com.bank.auth.infrastructure.rest.generated.model.TokenResponse;
import com.bank.auth.infrastructure.rest.generated.model.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Maps application models into generated REST models.
 */
@Component
public class AuthRestMapper {

	/**
	 * Converts an authentication result into a token response.
	 *
	 * @param result authentication result
	 * @return the REST token response
	 */
	public TokenResponse toTokenResponse(AuthResult result) {
		TokenResponse response = new TokenResponse();
		response.setAccessToken(result.accessToken());
		response.setTokenType(result.tokenType());
		response.setExpiresIn(result.expiresIn());
		response.setUsername(result.username());
		response.setRole(result.role());
		return response;
	}

	/**
	 * Converts a domain user into a user response.
	 *
	 * @param user domain user
	 * @return the REST user response
	 */
	public UserResponse toUserResponse(User user) {
		UserResponse response = new UserResponse();
		response.setId(user.id());
		response.setUsername(user.username());
		response.setRole(user.role().name());
		response.setStatus(user.status().name());
		return response;
	}
}
