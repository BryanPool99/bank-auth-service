package com.bank.auth.infrastructure.security;

import com.bank.auth.application.model.AuthResult;
import com.bank.auth.application.port.out.TokenIssuerPort;
import com.bank.auth.domain.User;
import io.reactivex.rxjava3.core.Single;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/**
 * Issues signed JWTs using Spring Security's {@link JwtEncoder}.
 */
@Component
@RequiredArgsConstructor
public class JwtTokenIssuer implements TokenIssuerPort {

	private final JwtEncoder jwtEncoder;

	private final JwtProperties properties;

	/**
	 * Issues a stateless access token containing the subject and role claims.
	 *
	 * @param user authenticated user
	 * @return the issued token and identity
	 */
	@Override
	public Single<AuthResult> issue(User user) {
		return Single.fromCallable(() -> {
			Instant issuedAt = Instant.now();
			JwtClaimsSet claims = JwtClaimsSet.builder()
					.issuer(properties.issuer())
					.issuedAt(issuedAt)
					.expiresAt(issuedAt.plusSeconds(properties.ttlSeconds()))
					.subject(user.username())
					.claim("roles", List.of(user.role().name()))
					.claim("uid", user.id())
					.build();
			JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
			String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
			return new AuthResult(token, "Bearer", properties.ttlSeconds(), user.username(), user.role().name());
		});
	}
}
