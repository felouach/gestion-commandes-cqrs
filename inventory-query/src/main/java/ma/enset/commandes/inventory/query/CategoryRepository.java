package ma.enset.commandes.inventory.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoryRepository extends JpaRepository<CategoryView, UUID> {}
