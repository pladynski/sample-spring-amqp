package pl.piomin.samples.amqp.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hypertube.sdk.InvocationContext;
import com.hypertube.sdk.RuntimeBridge;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ProducerService {

    private static final Logger LOG = LoggerFactory.getLogger(ProducerService.class);
    private static final String FACADE = "pl.piomin.services.amqp.listener.ListenerFacade";

    AtomicInteger counter = new AtomicInteger();

    private final String listenerGraftHost;
    private volatile InvocationContext facade;

    public ProducerService(
            @Value("${listener.graft.host:ws://localhost:19380/ws}") String listenerGraftHost) {
        this.listenerGraftHost = listenerGraftHost;
        LOG.info("Listener Graftcode host {}", listenerGraftHost);
    }

    private InvocationContext facade() {
        if (facade == null) {
            synchronized (this) {
                if (facade == null) {
                    LOG.info("Opening Graftcode WS to listener at {}", listenerGraftHost);
                    facade = RuntimeBridge.webSocket(
                            new com.hypertube.utils.connectiondata.WsConnectionData(listenerGraftHost))
                            .jvm().getType(FACADE).execute();
                }
            }
        }
        return facade;
    }

    public void send(String destination) {
        SampleMessage msg = new SampleMessage(counter.incrementAndGet(), "abc", "topic");
        String method = destination != null && destination.contains("direct")
                ? "onDirectMessage"
                : "onTopicMessage";
        Object result = facade().invokeStaticMethod(method,
                Integer.valueOf(msg.getId()), msg.getMessage(), msg.getType())
                .execute().getValue();
        LOG.info("Sending message: {} via {} -> {}", msg, method, result);
    }
}
