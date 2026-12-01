package ma.enset.commandes.order.contracts;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PlaceOrder(
        @TargetAggregateIdentifier UUID id, UUID customerId, Instant orderedAt, LocalDate deliveryDate,
        String deliveryAddress, List<OrderLine> lines
) {
    public PlaceOrder {
        lines = List.copyOf(lines);
    }
}
