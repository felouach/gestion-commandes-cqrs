package ma.enset.commandes.inventory.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import ma.enset.commandes.inventory.contracts.CategoryCreated;

import java.util.UUID;

@Entity
public class CategoryView {
    @Id
    private UUID id;
    private String name;
    private String description;

    protected CategoryView() {}

    public CategoryView(CategoryCreated event) {
        id = event.id();
        name = event.name();
        description = event.description();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
