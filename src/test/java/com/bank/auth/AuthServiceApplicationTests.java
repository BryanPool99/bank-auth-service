package com.bank.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifies that the Spring application context starts successfully.
 */
@SpringBootTest(properties = {
		"spring.data.mongodb.auto-index-creation=false",
		"spring.cache.type=simple",
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false",
		"bank.security.bootstrap-admin.enabled=false"
})
class AuthServiceApplicationTests {

	/**
	 * Loads the application context and fails if bean configuration is invalid.
	 */
	@Test
	void contextLoads() {
	}
}
