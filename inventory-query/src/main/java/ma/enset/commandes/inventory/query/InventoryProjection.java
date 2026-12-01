package ma.enset.commandes.inventory.query;

import ma.enset.commandes.inventory.contracts.CategoryCreated;
import ma.enset.commandes.inventory.contracts.ProductCreated;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("inventory-projection")
public class InventoryProjection {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryProjection(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @EventHandler
    public void on(CategoryCreated event) {
        categories.save(new CategoryView(event));
    }

    @EventHandler
    public void on(ProductCreated event) {
        products.save(new ProductView(event));
    }
}
