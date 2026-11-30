package ma.enset.commandes.customer.query;

import ma.enset.commandes.customer.contracts.CustomerRegistered;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("customer-projection")
public class CustomerProjection {
    private final Customers customers;

    public CustomerProjection(Customers customers) {
        this.customers = customers;
    }

    @EventHandler
    public void on(CustomerRegistered event) {
        customers.save(new CustomerView(event));
    }
}
