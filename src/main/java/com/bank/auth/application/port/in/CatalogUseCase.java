package com.bank.auth.application.port.in;

import java.util.List;

/**
 * Cached catalog use cases.
 */
public interface CatalogUseCase {

	/**
	 * Returns the available role names.
	 *
	 * @return role catalog
	 */
	List<String> roles();
}
