package pl.piomin.samples.amqp.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ProducerService {

    private static final Logger LOG = LoggerFactory.getLogger(ProducerService.class);

    AtomicInteger counter = new AtomicInteger();

    private RabbitTemplate rabbitTemplate;

    public ProducerService() {
    }

    @Autowired(required = false)
    public void setRabbitTemplate(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public SampleMessage send(String destination) {
        SampleMessage msg = new SampleMessage(counter.incrementAndGet(), "abc", "topic");
        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(destination, null, msg);
        }
        LOG.info("Sending message: {}", msg);
        return msg;
    }
}
