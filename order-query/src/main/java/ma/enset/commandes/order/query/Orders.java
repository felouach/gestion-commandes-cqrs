package ma.enset.commandes.order.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface Orders extends JpaRepository<OrderView, UUID> {}
