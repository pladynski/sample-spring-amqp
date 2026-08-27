package pl.piomin.samples.amqp.producer;

/**
 * Public Graftcode contract for the producer. Runs in the producer process.
 * Wraps the original {@link ProducerService} so the counter and
 * {@link SampleMessage} creation live in THIS JVM — the listener calls these
 * methods remotely over WS ({@code ws://localhost:19380/ws}).
 */
public class ProducerFacade {

	private static final Object LOCK = new Object();
	private static volatile ProducerService service;

	public static long hostPid() {
		return ProcessHandle.current().pid();
	}

	private static ProducerService service() {
		if (service != null) {
			return service;
		}
		synchronized (LOCK) {
			if (service == null) {
				service = new ProducerService();
				System.out.println("[producer pid=" + hostPid()
						+ "] ProducerService ready (counter + SampleMessage in this process)");
			}
		}
		return service;
	}

	public static SampleMessageDto sendToTopic() {
		SampleMessage msg = service().send("trx-events-topic");
		System.out.println("[producer pid=" + hostPid() + "] sendToTopic -> " + msg);
		return SampleMessageDto.from(msg);
	}

	public static SampleMessageDto sendToDirect() {
		SampleMessage msg = service().send("trx-events-direct");
		System.out.println("[producer pid=" + hostPid() + "] sendToDirect -> " + msg);
		return SampleMessageDto.from(msg);
	}
}
