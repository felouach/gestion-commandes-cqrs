package ma.enset.commandes.order.contracts;

import java.util.UUID;

public record OrderStatusChanged(UUID id, OrderStatus status) {}
