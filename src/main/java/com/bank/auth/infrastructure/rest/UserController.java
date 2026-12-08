package com.bank.auth.infrastructure.rest;

import com.bank.auth.application.port.in.UserUseCase;
import com.bank.auth.domain.UserRole;
import com.bank.auth.domain.UserStatus;
import com.bank.auth.domain.UserUpdate;
import com.bank.auth.infrastructure.rest.generated.api.UsersApi;
import com.bank.auth.infrastructure.rest.generated.model.UserRequest;
import com.bank.auth.infrastructure.rest.generated.model.UserResponse;
import com.bank.auth.infrastructure.rest.generated.model.UserUpdateRequest;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adapts the generated user management API to application use cases.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController implements UsersApi {

	private final UserUseCase userUseCase;

	private final AuthRestMapper mapper;

	/**
	 * Creates a user from the request body.
	 *
	 * @param userRequest user data
	 * @return the created user with HTTP 201
	 */
	@Override
	public Single<ResponseEntity<UserResponse>> createUser(UserRequest userRequest) {
		return Single.defer(() -> userUseCase.create(userRequest.getUsername(), userRequest.getPassword(),
						UserRole.from(userRequest.getRole())))
				.map(mapper::toUserResponse)
				.map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
	}

	/**
	 * Lists every registered user.
	 *
	 * @return the user list
	 */
	@Override
	public Single<ResponseEntity<List<UserResponse>>> getAllUsers() {
		return userUseCase.findAll()
				.toList()
				.map(users -> users.stream().map(mapper::toUserResponse).toList())
				.map(ResponseEntity::ok);
	}

	/**
	 * Returns a user by identifier.
	 *
	 * @param id user identifier
	 * @return the matching user
	 */
	@Override
	public Single<ResponseEntity<UserResponse>> getUserById(String id) {
		return userUseCase.findById(id)
				.map(mapper::toUserResponse)
				.map(ResponseEntity::ok);
	}

	/**
	 * Applies a partial update to a user.
	 *
	 * @param id user identifier
	 * @param userUpdateRequest requested changes
	 * @return the updated user
	 */
	@Override
	public Single<ResponseEntity<UserResponse>> updateUser(String id, UserUpdateRequest userUpdateRequest) {
		UserRole role = userUpdateRequest.getRole() == null ? null : UserRole.from(userUpdateRequest.getRole());
		UserStatus status = userUpdateRequest.getStatus() == null
				? null : UserStatus.from(userUpdateRequest.getStatus());
		UserUpdate update = new UserUpdate(role, status, userUpdateRequest.getPassword());
		return Single.defer(() -> userUseCase.update(id, update))
				.map(mapper::toUserResponse)
				.map(ResponseEntity::ok);
	}

	/**
	 * Deletes a user by identifier.
	 *
	 * @param id user identifier
	 * @return an empty response with HTTP 204
	 */
	@Override
	public Single<ResponseEntity<Void>> deleteUser(String id) {
		return userUseCase.delete(id)
				.andThen(Single.fromCallable(() -> ResponseEntity.noContent().build()));
	}
}
