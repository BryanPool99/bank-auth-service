package com.bank.auth.infrastructure.persistence.mongo;

import com.bank.auth.domain.UserRole;
import com.bank.auth.domain.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB representation of a user account.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class UserDocument {

	@Id
	private String id;

	@Indexed(unique = true)
	private String username;

	private String passwordHash;

	private UserRole role;

	private UserStatus status;
}
