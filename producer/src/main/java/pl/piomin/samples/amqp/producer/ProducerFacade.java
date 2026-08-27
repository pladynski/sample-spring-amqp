package pl.piomin.samples.amqp.producer;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Public Graftcode contract for the producer. Runs in the producer process.
 * Bootstraps the original {@link ProducerService} so the counter and message
 * creation live in THIS JVM — the listener calls these methods remotely over WS.
 */
public class ProducerFacade {

	private static final Object LOCK = new Object();
	private static volatile ProducerService service;

	private static final String[] APP_ARGS = new String[] {
			"--spring.main.web-application-type=none",
			"--spring.main.banner-mode=off",
			"--server.port=0",
			"--spring.task.scheduling.enabled=false",
			"--spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration,"
					+ "org.springframework.boot.autoconfigure.web.servlet.ServletWebServerFactoryAutoConfiguration" };

	public static long hostPid() {
		return ProcessHandle.current().pid();
	}

	private static ProducerService service() {
		if (service != null) {
			return service;
		}
		synchronized (LOCK) {
			if (service == null) {
				try {
					System.out.println("[producer pid=" + hostPid()
							+ "] bootstrapping original ProducerService in this process");
					Thread.currentThread().setContextClassLoader(ProducerService.class.getClassLoader());
					SpringApplication app = new SpringApplication(ProducerApplication.class);
					app.setWebApplicationType(WebApplicationType.NONE);
					app.setRegisterShutdownHook(false);
					app.setBannerMode(Banner.Mode.OFF);
					ConfigurableApplicationContext ctx = app.run(APP_ARGS);
					service = ctx.getBean(ProducerService.class);
					System.out.println("[producer pid=" + hostPid() + "] ProducerService ready");
				} catch (Throwable ex) {
					ex.printStackTrace(System.err);
					service = new ProducerService();
					System.out.println("[producer pid=" + hostPid()
							+ "] Spring bootstrap failed, using bare ProducerService");
				}
			}
		}
		return service;
	}

	/** Same as original {@code ProducerComponent.sendToTopic} -> {@code ProducerService.send}. */
	public static SampleMessageDto sendToTopic() {
		SampleMessage msg = service().send("trx-events-topic");
		System.out.println("[producer pid=" + hostPid() + "] sendToTopic -> " + msg);
		return SampleMessageDto.from(msg);
	}

	/** Same as original {@code ProducerComponent.sendToDirect} -> {@code ProducerService.send}. */
	public static SampleMessageDto sendToDirect() {
		SampleMessage msg = service().send("trx-events-direct");
		System.out.println("[producer pid=" + hostPid() + "] sendToDirect -> " + msg);
		return SampleMessageDto.from(msg);
	}
}
