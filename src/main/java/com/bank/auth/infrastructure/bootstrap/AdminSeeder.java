package com.bank.auth.infrastructure.bootstrap;

import com.bank.auth.application.port.in.UserUseCase;
import com.bank.auth.domain.UserRole;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Seeds a default administrator the first time the service starts against an empty database.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "bank.security.bootstrap-admin.enabled", havingValue = "true",
		matchIfMissing = true)
public class AdminSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

	private static final String ADMIN_USERNAME = "admin";

	private static final String ADMIN_PASSWORD = "admin123";

	private final UserUseCase userUseCase;

	/**
	 * Creates the default administrator when it does not exist yet.
	 *
	 * @param args application arguments
	 */
	@Override
	public void run(ApplicationArguments args) {
		try {
			boolean absent = !Boolean.TRUE.equals(userUseCase.existsByUsername(ADMIN_USERNAME).blockingGet());
			if (absent) {
				userUseCase.create(ADMIN_USERNAME, ADMIN_PASSWORD, UserRole.ADMIN).blockingGet();
				log.info("Seeded default administrator username={}", ADMIN_USERNAME);
			}
		} catch (RuntimeException exception) {
			log.warn("Could not seed default administrator: {}", exception.getMessage());
		}
	}
}
