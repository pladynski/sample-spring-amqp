package pl.piomin.services.amqp.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Originally {@code @RabbitListener} on topic/direct exchanges. Now pulls the
 * same messages from the remote producer via Graftcode ({@link ProducerClient}).
 */
@Component
public class ListenerComponent {

	private static final Logger LOG = LoggerFactory.getLogger(ListenerComponent.class);

	private final ProducerClient producer;

	public ListenerComponent(ProducerClient producer) {
		this.producer = producer;
	}

	@Scheduled(fixedRate = 5000)
	public void onTopicMessage() {
		SampleMessage message = producer.sendToTopic();
		LOG.info("Message received (topic): {}", message);
	}

	@Scheduled(fixedRate = 2000)
	public void onDirectMessage() {
		SampleMessage message = producer.sendToDirect();
		LOG.info("Message received (direct): {}", message);
	}

}
