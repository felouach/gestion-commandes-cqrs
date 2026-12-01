package ma.enset.commandes.analytics;

import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TopologyTestDriver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderAnalyticsTest {
    @Test
    void countsEachOrderOnceInItsFiveSecondWindow(@TempDir Path stateDirectory) {
        StreamsBuilder builder = new StreamsBuilder();
        new OrderAnalytics().orderWindows(builder);

        Properties properties = new Properties();
        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "order-windows-test");
        properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        properties.put(StreamsConfig.STATE_DIR_CONFIG, stateDirectory.toString());

        try (TopologyTestDriver driver = new TopologyTestDriver(builder.build(), properties)) {
            var input = driver.createInputTopic(
                    OrderKafkaPublisher.TOPIC, new StringSerializer(), new StringSerializer());
            input.pipeInput("order-1", "270.00", Instant.ofEpochMilli(500));
            input.pipeInput("order-1", "270.00", Instant.ofEpochMilli(500));
            input.pipeInput("order-2", "19.95", Instant.ofEpochMilli(4999));
            input.pipeInput("order-3", "2.03", Instant.ofEpochMilli(5000));

            var windows = driver.<String, OrderAnalytics.OrderTotals>getWindowStore(OrderAnalytics.WINDOWS);
            assertEquals(new OrderAnalytics.OrderTotals(2, new BigDecimal("289.95")),
                    windows.fetch(OrderAnalytics.GROUP, 0));
            assertEquals(new OrderAnalytics.OrderTotals(1, new BigDecimal("2.03")),
                    windows.fetch(OrderAnalytics.GROUP, 5000));
        }
    }
}
