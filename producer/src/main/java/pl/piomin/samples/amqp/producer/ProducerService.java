package pl.piomin.samples.amqp.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ProducerService {

    private static final Logger LOG = LoggerFactory.getLogger(ProducerService.class);

    AtomicInteger counter = new AtomicInteger();

    public ProducerService() {
    }

    /**
     * Original send logic (counter + SampleMessage). AMQP publish replaced by
     * Graftcode: {@link ProducerFacade} returns the message to the remote listener over WS.
     */
    public SampleMessage send(String destination) {
        SampleMessage msg = new SampleMessage(counter.incrementAndGet(), "abc", "topic");
        LOG.info("Sending message to {}: {}", destination, msg);
        return msg;
    }
}
