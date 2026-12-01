package ma.enset.commandes.inventory.command;

import ma.enset.commandes.inventory.contracts.CreateProduct;
import ma.enset.commandes.inventory.contracts.ProductCreated;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class ProductAggregate {
    @AggregateIdentifier
    private UUID id;

    protected ProductAggregate() {}

    @CommandHandler
    public ProductAggregate(CreateProduct command) {
        apply(new ProductCreated(command.id(), command.categoryId(), command.name(), command.price(), command.stock(), command.status()));
    }

    @EventSourcingHandler
    public void on(ProductCreated event) {
        id = event.id();
    }
}
