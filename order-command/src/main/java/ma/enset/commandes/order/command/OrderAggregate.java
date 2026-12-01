package ma.enset.commandes.order.command;

import ma.enset.commandes.order.contracts.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier
    private UUID id;
    private OrderStatus status;

    protected OrderAggregate() {}

    @CommandHandler
    public OrderAggregate(PlaceOrder command) {
        if (command.lines().isEmpty()) {
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne");
        }

        BigDecimal total = command.lines().stream()
                .map(OrderLine::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        apply(new OrderPlaced(command.id(), command.customerId(), command.orderedAt(),
                command.deliveryDate(), command.deliveryAddress(), command.lines(), total));
    }

    @CommandHandler
    public void handle(ChangeOrderStatus command) {
        boolean allowed = switch (status) {
            case CREATED -> command.status() == OrderStatus.ACTIVATED || command.status() == OrderStatus.ABANDONED;
            case ACTIVATED -> command.status() == OrderStatus.PREPARING || command.status() == OrderStatus.ABANDONED;
            case PREPARING -> command.status() == OrderStatus.SHIPPED;
            case SHIPPED -> command.status() == OrderStatus.DELIVERED;
            case ABANDONED, DELIVERED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Changement de statut invalide");
        }
        apply(new OrderStatusChanged(id, command.status()));
    }

    @EventSourcingHandler
    public void on(OrderPlaced event) {
        id = event.id();
        status = OrderStatus.CREATED;
    }

    @EventSourcingHandler
    public void on(OrderStatusChanged event) {
        status = event.status();
    }
}
