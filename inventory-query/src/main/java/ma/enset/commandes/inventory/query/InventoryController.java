package ma.enset.commandes.inventory.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class InventoryController {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryController(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @GetMapping("/categories")
    public Page<CategoryView> categories(Pageable page) {
        return categories.findAll(page);
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<CategoryView> category(@PathVariable UUID id) {
        return ResponseEntity.of(categories.findById(id));
    }

    @GetMapping("/products")
    public Page<ProductView> products(Pageable page) {
        return products.findAll(page);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductView> product(@PathVariable UUID id) {
        return ResponseEntity.of(products.findById(id));
    }
}
