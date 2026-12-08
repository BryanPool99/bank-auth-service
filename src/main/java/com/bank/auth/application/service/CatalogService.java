package com.bank.auth.application.service;

import com.bank.auth.application.port.in.CatalogUseCase;
import com.bank.auth.domain.UserRole;
import java.util.Arrays;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Serves small reference catalogs cached in Redis.
 */
@Service
public class CatalogService implements CatalogUseCase {

	/**
	 * Returns the available role names, caching the result in Redis.
	 *
	 * @return role catalog
	 */
	@Override
	@Cacheable(cacheNames = "auth-catalogs", key = "'roles'")
	public List<String> roles() {
		return Arrays.stream(UserRole.values()).map(Enum::name).toList();
	}
}
