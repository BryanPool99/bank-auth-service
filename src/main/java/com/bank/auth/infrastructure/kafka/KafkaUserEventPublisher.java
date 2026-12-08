package com.bank.auth.infrastructure.kafka;

import com.bank.auth.application.port.out.UserEventPublisherPort;
import com.bank.auth.domain.User;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes user lifecycle events to Kafka.
 */
@Component
@RequiredArgsConstructor
public class KafkaUserEventPublisher implements UserEventPublisherPort {

	private static final Logger log = LoggerFactory.getLogger(KafkaUserEventPublisher.class);

	private final KafkaTemplate<String, Object> kafkaTemplate;

	@Value("${bank.kafka.topics.user-created}")
	private String userCreatedTopic;

	/**
	 * Publishes a user-created event keyed by user id.
	 *
	 * @param user created user
	 */
	@Override
	public void publishUserCreated(User user) {
		UserCreatedEvent event = new UserCreatedEvent(user.id(), user.username(), user.role().name());
		kafkaTemplate.send(userCreatedTopic, user.id(), event)
				.whenComplete((result, error) -> {
					if (error != null) {
						log.warn("Could not publish user-created event for id={}: {}",
								user.id(), error.getMessage());
					}
				});
	}
}
