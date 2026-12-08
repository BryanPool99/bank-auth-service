package com.bank.auth.infrastructure.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Configures stateless JWT security for the reactive API.
 */
@Configuration
@EnableWebFluxSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

	/**
	 * Provides BCrypt password hashing.
	 *
	 * @return the password encoder
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * Builds the HMAC signing key from the configured secret.
	 *
	 * @param properties JWT settings
	 * @return the signing key
	 */
	private SecretKeySpec secretKey(JwtProperties properties) {
		byte[] keyBytes = Base64.getDecoder().decode(properties.secret());
		return new SecretKeySpec(keyBytes, "HmacSHA256");
	}

	/**
	 * Creates the JWT encoder used to sign access tokens.
	 *
	 * @param properties JWT settings
	 * @return the JWT encoder
	 */
	@Bean
	public JwtEncoder jwtEncoder(JwtProperties properties) {
		JWKSource<SecurityContext> source = new ImmutableSecret<>(secretKey(properties));
		return new NimbusJwtEncoder(source);
	}

	/**
	 * Creates the JWT decoder used to validate access tokens.
	 *
	 * @param properties JWT settings
	 * @return the reactive JWT decoder
	 */
	@Bean
	public ReactiveJwtDecoder jwtDecoder(JwtProperties properties) {
		return NimbusReactiveJwtDecoder.withSecretKey(secretKey(properties))
				.macAlgorithm(MacAlgorithm.HS256)
				.build();
	}

	/**
	 * Maps the {@code roles} claim into Spring Security authorities.
	 *
	 * @return the reactive authentication converter
	 */
	@Bean
	public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
		JwtAuthenticationConverter delegate = new JwtAuthenticationConverter();
		delegate.setJwtGrantedAuthoritiesConverter(jwt -> {
			List<String> roles = jwt.getClaimAsStringList("roles");
			if (roles == null) {
				roles = List.of();
			}
			return roles.stream()
					.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
					.collect(Collectors.toList());
		});
		return new ReactiveJwtAuthenticationConverterAdapter(delegate);
	}

	/**
	 * Defines the stateless security policy.
	 *
	 * @param http HTTP security builder
	 * @param jwtAuthenticationConverter reactive JWT authentication converter
	 * @return the security filter chain
	 */
	@Bean
	public SecurityWebFilterChain securityWebFilterChain(
			ServerHttpSecurity http,
			Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter) {
		return http
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
				.formLogin(ServerHttpSecurity.FormLoginSpec::disable)
				.authorizeExchange(exchanges -> exchanges
						.pathMatchers("/api/v1/auth/login", "/actuator/**").permitAll()
						.pathMatchers("/api/v1/users/**").hasRole("ADMIN")
						.anyExchange().authenticated())
				.oauth2ResourceServer(oauth2 -> oauth2
						.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
				.build();
	}
}
