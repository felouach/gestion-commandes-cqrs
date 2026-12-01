package ma.enset.commandes.inventory.contracts;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record CreateCategory(@TargetAggregateIdentifier UUID id, String name, String description) {}
