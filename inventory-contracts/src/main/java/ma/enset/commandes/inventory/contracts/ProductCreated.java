package ma.enset.commandes.inventory.contracts;

import java.util.UUID;
import java.math.BigDecimal;

public record ProductCreated(UUID id, UUID categoryId, String name, BigDecimal price, int stock, ProductStatus status) {}
