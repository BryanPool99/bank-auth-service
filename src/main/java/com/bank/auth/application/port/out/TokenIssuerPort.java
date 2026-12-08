package com.bank.auth.application.port.out;

import com.bank.auth.application.model.AuthResult;
import com.bank.auth.domain.User;
import io.reactivex.rxjava3.core.Single;

/**
 * Output port that issues signed access tokens.
 */
public interface TokenIssuerPort {

	/**
	 * Issues a token for the given user.
	 *
	 * @param user authenticated user
	 * @return the issued token and identity
	 */
	Single<AuthResult> issue(User user);
}
