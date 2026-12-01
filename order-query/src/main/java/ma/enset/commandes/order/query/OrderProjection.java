package ma.enset.commandes.order.query;

import ma.enset.commandes.order.contracts.OrderPlaced;
import ma.enset.commandes.order.contracts.OrderStatusChanged;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("order-projection")
public class OrderProjection {
    private final Orders orders;

    public OrderProjection(Orders orders) {
        this.orders = orders;
    }

    @EventHandler
    public void on(OrderPlaced event) {
        orders.save(new OrderView(event));
    }

    @EventHandler
    @Transactional
    public void on(OrderStatusChanged event) {
        orders.findById(event.id()).orElseThrow().changeStatus(event.status());
    }
}
