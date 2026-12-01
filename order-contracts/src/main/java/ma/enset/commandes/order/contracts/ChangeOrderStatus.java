package ma.enset.commandes.order.contracts;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record ChangeOrderStatus(@TargetAggregateIdentifier UUID id, OrderStatus status) {}
