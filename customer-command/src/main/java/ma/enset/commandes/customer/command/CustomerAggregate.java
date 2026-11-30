package ma.enset.commandes.customer.command;

import ma.enset.commandes.customer.contracts.CustomerRegistered;
import ma.enset.commandes.customer.contracts.RegisterCustomer;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier
    private UUID id;

    protected CustomerAggregate() {}

    @CommandHandler
    public CustomerAggregate(RegisterCustomer command) {
        apply(new CustomerRegistered(
                command.id(), command.name(), command.address(), command.email(), command.phone()
        ));
    }

    @EventSourcingHandler
    public void on(CustomerRegistered event) {
        id = event.id();
    }
}
