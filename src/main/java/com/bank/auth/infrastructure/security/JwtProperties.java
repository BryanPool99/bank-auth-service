package com.bank.auth.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT signing and validation settings.
 *
 * @param issuer token issuer claim
 * @param ttlSeconds access token lifetime in seconds
 * @param secret Base64-encoded HMAC secret
 */
@ConfigurationProperties(prefix = "bank.security.jwt")
public record JwtProperties(String issuer, long ttlSeconds, String secret) {
}
