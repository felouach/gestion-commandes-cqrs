package ma.enset.commandes.inventory.command;

import ma.enset.commandes.inventory.contracts.CreateCategory;
import ma.enset.commandes.inventory.contracts.CategoryCreated;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class CategoryAggregate {
    @AggregateIdentifier
    private UUID id;

    protected CategoryAggregate() {}

    @CommandHandler
    public CategoryAggregate(CreateCategory command) {
        apply(new CategoryCreated(command.id(), command.name(), command.description()));
    }

    @EventSourcingHandler
    public void on(CategoryCreated event) {
        id = event.id();
    }
}
