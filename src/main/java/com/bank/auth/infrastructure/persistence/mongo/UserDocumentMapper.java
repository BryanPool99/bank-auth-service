package com.bank.auth.infrastructure.persistence.mongo;

import com.bank.auth.domain.User;
import org.springframework.stereotype.Component;

/**
 * Maps users between the domain and MongoDB documents.
 */
@Component
public class UserDocumentMapper {

	/**
	 * Converts a domain user into a MongoDB document.
	 *
	 * @param user domain user
	 * @return the MongoDB document
	 */
	public UserDocument toDocument(User user) {
		return new UserDocument(user.id(), user.username(), user.passwordHash(), user.role(), user.status());
	}

	/**
	 * Converts a MongoDB document into a domain user.
	 *
	 * @param document MongoDB document
	 * @return the domain user
	 */
	public User toDomain(UserDocument document) {
		return new User(document.getId(), document.getUsername(), document.getPasswordHash(),
				document.getRole(), document.getStatus());
	}
}
