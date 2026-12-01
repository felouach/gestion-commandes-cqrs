package ma.enset.commandes.inventory.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import ma.enset.commandes.inventory.contracts.ProductStatus;
import ma.enset.commandes.inventory.contracts.ProductCreated;

import java.util.UUID;
import java.math.BigDecimal;

@Entity
public class ProductView {
    @Id
    private UUID id;
    private UUID categoryId;
    private String name;
    @Column(precision = 14, scale = 2)
    private BigDecimal price;
    private int stock;
    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    protected ProductView() {}

    public ProductView(ProductCreated event) {
        id = event.id();
        categoryId = event.categoryId();
        name = event.name();
        price = event.price();
        stock = event.stock();
        status = event.status();
    }

    public UUID getId() {
        return id;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public ProductStatus getStatus() {
        return status;
    }
}
