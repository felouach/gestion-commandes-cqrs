package ma.enset.commandes.customer.contracts;

import java.util.UUID;

public record CustomerRegistered(UUID id, String name, String address, String email, String phone) {}
