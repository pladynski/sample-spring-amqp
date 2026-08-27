package pl.piomin.services.amqp.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.hypertube.sdk.InvocationContext;
import com.hypertube.sdk.RuntimeBridge;

/**
 * Listener-side client. Calls the remote producer node's Graftcode facade over
 * WebSocket — same topology as receiving from RabbitMQ topic/direct exchanges.
 * Producer counter and message creation live only on that node.
 */
@Component
public class ProducerClient {

	private static final String FACADE = "pl.piomin.samples.amqp.producer.ProducerFacade";

	private final Logger log = LoggerFactory.getLogger(ProducerClient.class);

	private final String producerGraftHost;
	private volatile InvocationContext facade;

	public ProducerClient(
			@Value("${producer.graft.host:ws://localhost:19380/ws}") String producerGraftHost) {
		this.producerGraftHost = producerGraftHost;
		log.info("Producer Graftcode host {}", producerGraftHost);
	}

	private InvocationContext facade() {
		if (facade == null) {
			synchronized (this) {
				if (facade == null) {
					log.info("Opening Graftcode WS to producer at {}", producerGraftHost);
					facade = RuntimeBridge.webSocket(
							new com.hypertube.utils.connectiondata.WsConnectionData(producerGraftHost))
							.jvm().getType(FACADE).execute();
				}
			}
		}
		return facade;
	}

	public long hostPid() {
		Object value = facade().invokeStaticMethod("hostPid").execute().getValue();
		return ((Number) value).longValue();
	}

	public SampleMessage sendToTopic() {
		InvocationContext one = facade().invokeStaticMethod("sendToTopic").execute();
		return toMessage(one);
	}

	public SampleMessage sendToDirect() {
		InvocationContext one = facade().invokeStaticMethod("sendToDirect").execute();
		return toMessage(one);
	}

	private SampleMessage toMessage(InvocationContext msg) {
		int id = ((Number) msg.getInstanceField("id").execute().getValue()).intValue();
		String message = (String) msg.getInstanceField("message").execute().getValue();
		String type = (String) msg.getInstanceField("type").execute().getValue();
		return new SampleMessage(Integer.valueOf(id), message, type);
	}
}
