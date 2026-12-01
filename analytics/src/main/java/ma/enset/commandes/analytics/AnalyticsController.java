package ma.enset.commandes.analytics;

import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@RestController
public class AnalyticsController {
    private final StreamsBuilderFactoryBean streams;

    public AnalyticsController(StreamsBuilderFactoryBean streams) {
        this.streams = streams;
    }

    @GetMapping("/api/analytics/orders")
    public List<OrderWindow> recentWindows() {
        KafkaStreams kafkaStreams = streams.getKafkaStreams();
        if (kafkaStreams == null) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Calcul en cours de démarrage");
        }

        try {
            ReadOnlyWindowStore<String, OrderAnalytics.OrderTotals> store = kafkaStreams.store(
                    StoreQueryParameters.fromNameAndType(OrderAnalytics.WINDOWS, QueryableStoreTypes.windowStore()));
            Instant end = Instant.now();
            List<OrderWindow> windows = new ArrayList<>();
            try (var entries = store.backwardFetch(OrderAnalytics.GROUP, end.minusSeconds(300), end)) {
                while (entries.hasNext()) {
                    var entry = entries.next();
                    Instant start = Instant.ofEpochMilli(entry.key);
                    windows.add(new OrderWindow(start, start.plusSeconds(5), entry.value.count(), entry.value.total()));
                }
            }
            return windows;
        } catch (InvalidStateStoreException unavailable) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Calcul en cours de démarrage", unavailable);
        }
    }

    public record OrderWindow(Instant start, Instant end, long count, BigDecimal total) {}
}
