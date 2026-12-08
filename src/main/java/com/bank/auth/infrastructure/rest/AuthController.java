package com.bank.auth.infrastructure.rest;

import com.bank.auth.application.port.in.AuthUseCase;
import com.bank.auth.infrastructure.rest.generated.api.AuthApi;
import com.bank.auth.infrastructure.rest.generated.model.LoginRequest;
import com.bank.auth.infrastructure.rest.generated.model.TokenResponse;
import com.bank.auth.infrastructure.rest.generated.model.UserResponse;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adapts the generated authentication API to application use cases.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController implements AuthApi {

	private final AuthUseCase authUseCase;

	private final AuthRestMapper mapper;

	/**
	 * Authenticates a user and returns a signed JWT.
	 *
	 * @param loginRequest credentials
	 * @return the issued token
	 */
	@Override
	public Single<ResponseEntity<TokenResponse>> login(LoginRequest loginRequest) {
		return authUseCase.login(loginRequest.getUsername(), loginRequest.getPassword())
				.map(mapper::toTokenResponse)
				.map(ResponseEntity::ok);
	}

	/**
	 * Returns the currently authenticated user.
	 *
	 * @return the current user
	 */
	@Override
	public Single<ResponseEntity<UserResponse>> getCurrentUser() {
		return Single.fromPublisher(ReactiveSecurityContextHolder.getContext())
				.map(securityContext -> securityContext.getAuthentication().getName())
				.flatMap(authUseCase::currentUser)
				.map(mapper::toUserResponse)
				.map(ResponseEntity::ok);
	}
}
