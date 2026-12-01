package ma.enset.commandes.inventory.contracts;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;
import java.math.BigDecimal;

public record CreateProduct(@TargetAggregateIdentifier UUID id, UUID categoryId, String name, BigDecimal price, int stock, ProductStatus status) {}
