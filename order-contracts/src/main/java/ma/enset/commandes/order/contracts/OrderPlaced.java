package ma.enset.commandes.order.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrderPlaced(
        UUID id, UUID customerId, Instant orderedAt, LocalDate deliveryDate,
        String deliveryAddress, List<OrderLine> lines, BigDecimal total
) {
    public OrderPlaced {
        lines = List.copyOf(lines);
    }
}
