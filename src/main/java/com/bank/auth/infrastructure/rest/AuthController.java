package com.bank.auth.infrastructure.rest;

import com.bank.auth.application.port.in.AuthUseCase;
import com.bank.auth.infrastructure.rest.generated.model.LoginRequest;
import com.bank.auth.infrastructure.rest.generated.model.TokenResponse;
import com.bank.auth.infrastructure.rest.generated.model.UserResponse;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adapts authentication use cases to the REST API.
 *
 * <p>The controller receives the resolved {@link Authentication} as a method
 * argument. This keeps the security context available to the reactive handler
 * and avoids losing the Reactor context when bridging into RxJava.</p>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {

	private final AuthUseCase authUseCase;

	private final AuthRestMapper mapper;

	/**
	 * Authenticates a user and returns a signed JWT.
	 *
	 * @param loginRequest credentials
	 * @return the issued token
	 */
	@PostMapping("/auth/login")
	public Single<ResponseEntity<TokenResponse>> login(@RequestBody LoginRequest loginRequest) {
		return authUseCase.login(loginRequest.getUsername(), loginRequest.getPassword())
				.map(mapper::toTokenResponse)
				.map(ResponseEntity::ok);
	}

	/**
	 * Returns the currently authenticated user.
	 *
	 * @param authentication resolved authentication
	 * @return the current user
	 */
	@GetMapping("/auth/me")
	public Single<ResponseEntity<UserResponse>> getCurrentUser(Authentication authentication) {
		return authUseCase.currentUser(authentication.getName())
				.map(mapper::toUserResponse)
				.map(ResponseEntity::ok);
	}
}
