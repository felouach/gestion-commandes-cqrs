package ma.enset.commandes.order.command;

import ma.enset.commandes.order.contracts.ChangeOrderStatus;
import ma.enset.commandes.order.contracts.OrderLine;
import ma.enset.commandes.order.contracts.OrderPlaced;
import ma.enset.commandes.order.contracts.OrderStatus;
import ma.enset.commandes.order.contracts.OrderStatusChanged;
import ma.enset.commandes.order.contracts.PlaceOrder;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

class OrderAggregateTest {
    private final UUID orderId = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();
    private final Instant orderedAt = Instant.parse("2026-11-01T10:00:00Z");
    private final LocalDate deliveryDate = LocalDate.of(2026, 11, 3);
    private final String address = "20 avenue de la Gare";
    private final List<OrderLine> lines = List.of(new OrderLine(UUID.randomUUID(), UUID.randomUUID(), 2,
            new BigDecimal("150.00"), new BigDecimal("10")));
    private final OrderPlaced placed = new OrderPlaced(orderId, customerId, orderedAt, deliveryDate, address,
            lines, new BigDecimal("270.00"));
    private final AggregateTestFixture<OrderAggregate> fixture = new AggregateTestFixture<>(OrderAggregate.class);

    @Test
    void recordsTheDiscountedTotal() {
        fixture.givenNoPriorActivity()
                .when(new PlaceOrder(orderId, customerId, orderedAt, deliveryDate, address, lines))
                .expectSuccessfulHandlerExecution()
                .expectEvents(placed);
    }

    @Test
    void reconstructsTheStatusFromEventsBeforeShipping() {
        fixture.given(placed, new OrderStatusChanged(orderId, OrderStatus.ACTIVATED),
                        new OrderStatusChanged(orderId, OrderStatus.PREPARING))
                .when(new ChangeOrderStatus(orderId, OrderStatus.SHIPPED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new OrderStatusChanged(orderId, OrderStatus.SHIPPED));
    }

    @Test
    void preventsShippingAnOrderThatHasNotBeenPrepared() {
        fixture.given(placed)
                .when(new ChangeOrderStatus(orderId, OrderStatus.SHIPPED))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }
}
