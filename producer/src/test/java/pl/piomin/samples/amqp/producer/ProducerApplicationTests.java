package pl.piomin.samples.amqp.producer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.task.scheduling.enabled=false",
		"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration"
})
public class ProducerApplicationTests {

    @Autowired
    ProducerService service;

    @Test
    void startup() {
        service.send("trx-events-topic");
    }
}
