import pl.piomin.services.amqp.listener.ProducerClient;
import pl.piomin.services.amqp.listener.SampleMessage;

/**
 * Separate-JVM caller. Talks to producer Graftcode node over WS.
 * Must not load ProducerApplication / ProducerService into this process.
 */
public class SmokeRemote {

	public static void main(String[] args) {
		long callerPid = ProcessHandle.current().pid();
		String producerHost = env("PRODUCER_GRAFT_HOST", "ws://localhost:19380/ws");
		System.out.println("== Graftcode min smoke (remote producer, original ProducerService) ==");
		System.out.println("caller pid          = " + callerPid);
		System.out.println("producer host       = " + producerHost);

		ProducerClient producer = new ProducerClient(producerHost);

		long producerPid = producer.hostPid();
		System.out.println("producer.hostPid()  = " + producerPid);

		if (producerPid == callerPid) {
			fail("producer.hostPid() equals caller pid — call stayed in-process");
		}

		SampleMessage topic = producer.sendToTopic();
		System.out.println("ProducerClient.sendToTopic() id=" + topic.getId()
				+ " message=" + topic.getMessage() + " type=" + topic.getType());
		if (topic.getId() == null || topic.getId().intValue() < 1) {
			fail("expected SampleMessage id >= 1 from ProducerService counter");
		}
		if (!"abc".equals(topic.getMessage())) {
			fail("expected original message body 'abc', got " + topic.getMessage());
		}

		SampleMessage direct = producer.sendToDirect();
		System.out.println("ProducerClient.sendToDirect() id=" + direct.getId()
				+ " message=" + direct.getMessage() + " type=" + direct.getType());
		if (direct.getId() == null || direct.getId().intValue() <= topic.getId().intValue()) {
			fail("expected counter to increment across remote calls");
		}

		System.out.println("REMOTE PROOF: caller pid=" + callerPid + " producer pid=" + producerPid
				+ " — ProducerClient crossed WS to the producer process.");
		System.out.println("SMOKE TEST PASSED");
		System.exit(0);
	}

	private static String env(String key, String fallback) {
		String value = System.getenv(key);
		if (value == null || value.trim().isEmpty()) {
			return fallback;
		}
		return value.trim();
	}

	private static void fail(String message) {
		System.out.println("SMOKE TEST FAILED: " + message);
		throw new IllegalStateException(message);
	}
}
