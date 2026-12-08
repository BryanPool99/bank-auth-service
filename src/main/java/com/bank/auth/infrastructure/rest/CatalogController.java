package com.bank.auth.infrastructure.rest;

import com.bank.auth.application.port.in.CatalogUseCase;
import com.bank.auth.infrastructure.rest.generated.api.CatalogApi;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves cached reference catalogs.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogController implements CatalogApi {

	private final CatalogUseCase catalogUseCase;

	/**
	 * Returns the available role names.
	 *
	 * @return the role catalog
	 */
	@Override
	public Single<ResponseEntity<List<String>>> getRolesCatalog() {
		return Single.fromCallable(catalogUseCase::roles)
				.map(ResponseEntity::ok);
	}
}
