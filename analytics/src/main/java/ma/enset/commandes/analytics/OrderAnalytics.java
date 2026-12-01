package ma.enset.commandes.analytics;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.processor.api.FixedKeyProcessor;
import org.apache.kafka.streams.processor.api.FixedKeyProcessorContext;
import org.apache.kafka.streams.processor.api.FixedKeyRecord;
import org.apache.kafka.streams.state.KeyValueStore;
import org.apache.kafka.streams.state.Stores;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.math.BigDecimal;
import java.time.Duration;

@Configuration
public class OrderAnalytics {
    static final String WINDOWS = "order-windows";
    static final String GROUP = "orders";
    private static final String SEEN = "published-order-ids";
    private static final Duration WINDOW_SIZE = Duration.ofSeconds(5);

    @Bean
    ConfigurerModule retryKafkaPublishing() {
        return configurer -> configurer.eventProcessing().registerListenerInvocationErrorHandler(
                "order-kafka", configuration -> PropagatingErrorHandler.instance());
    }

    @Bean
    NewTopic orderEventsTopic() {
        return TopicBuilder.name(OrderKafkaPublisher.TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    KTable<Windowed<String>, OrderTotals> orderWindows(StreamsBuilder builder) {
        builder.addStateStore(Stores.keyValueStoreBuilder(
                Stores.persistentKeyValueStore(SEEN), Serdes.String(), Serdes.Long()));

        return builder.stream(OrderKafkaPublisher.TOPIC, Consumed.with(Serdes.String(), Serdes.String()))
                .processValues(Deduplicate::new, SEEN)
                .groupBy((id, total) -> GROUP, Grouped.with(Serdes.String(), Serdes.String()))
                .windowedBy(TimeWindows.ofSizeAndGrace(WINDOW_SIZE, WINDOW_SIZE))
                .aggregate(OrderTotals::empty, (key, amount, totals) -> totals.add(new BigDecimal(amount)),
                        Materialized.<String, OrderTotals, WindowStore<Bytes, byte[]>>as(WINDOWS)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(new JsonSerde<>(OrderTotals.class))
                                .withRetention(Duration.ofHours(1)));
    }

    public record OrderTotals(long count, BigDecimal total) {
        static OrderTotals empty() {
            return new OrderTotals(0, BigDecimal.ZERO);
        }

        OrderTotals add(BigDecimal amount) {
            return new OrderTotals(count + 1, total.add(amount));
        }
    }

    private static class Deduplicate implements FixedKeyProcessor<String, String, String> {
        private FixedKeyProcessorContext<String, String> context;
        private KeyValueStore<String, Long> seen;

        @Override
        public void init(FixedKeyProcessorContext<String, String> context) {
            this.context = context;
            seen = context.getStateStore(SEEN);
        }

        @Override
        public void process(FixedKeyRecord<String, String> record) {
            if (seen.get(record.key()) == null) {
                seen.put(record.key(), record.timestamp());
                context.forward(record);
            }
        }
    }
}
