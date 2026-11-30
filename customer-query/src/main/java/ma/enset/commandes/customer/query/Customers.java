package ma.enset.commandes.customer.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface Customers extends JpaRepository<CustomerView, UUID> {}
