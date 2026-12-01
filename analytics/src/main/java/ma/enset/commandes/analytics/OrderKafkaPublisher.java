package ma.enset.commandes.analytics;

import ma.enset.commandes.order.contracts.OrderPlaced;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ProcessingGroup("order-kafka")
public class OrderKafkaPublisher {
    static final String TOPIC = "orders.placed";

    private final KafkaTemplate<String, String> kafka;

    public OrderKafkaPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    @EventHandler
    public void on(OrderPlaced order) throws Exception {
        kafka.send(TOPIC, null, order.orderedAt().toEpochMilli(), order.id().toString(),
                order.total().toPlainString()).get(15, TimeUnit.SECONDS);
    }
}
