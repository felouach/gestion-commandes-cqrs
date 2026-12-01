package ma.enset.commandes.inventory.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ma.enset.commandes.inventory.contracts.CreateCategory;
import ma.enset.commandes.inventory.contracts.CreateProduct;
import ma.enset.commandes.inventory.contracts.ProductStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@RestController
@RequestMapping("/api")
public class InventoryController {
    private final CommandGateway commands;
    private final RestClient inventory;

    public InventoryController(CommandGateway commands, RestClient.Builder builder,
                               @Value("${inventory.query-url:http://localhost:8084}") String queryUrl) {
        this.commands = commands;
        this.inventory = builder.baseUrl(queryUrl).build();
    }

    @PostMapping("/categories")
    public CompletableFuture<ResponseEntity<ResourceId>> createCategory(@Valid @RequestBody CategoryRequest request) {
        UUID id = UUID.randomUUID();
        return commands.send(new CreateCategory(id, request.name(), request.description()))
                .thenApply(result -> created("categories", id));
    }

    @PostMapping("/products")
    public CompletableFuture<ResponseEntity<ResourceId>> createProduct(@Valid @RequestBody ProductRequest request) {
        try {
            inventory.get().uri("/api/categories/{id}", request.categoryId()).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound missingCategory) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Catégorie inconnue");
        }

        UUID id = UUID.randomUUID();
        return commands.send(new CreateProduct(id, request.categoryId(), request.name(),
                        request.price(), request.stock(), request.status()))
                .thenApply(result -> created("products", id));
    }

    private ResponseEntity<ResourceId> created(String collection, UUID id) {
        return ResponseEntity.created(URI.create("/api/" + collection + "/" + id)).body(new ResourceId(id));
    }

    public record CategoryRequest(@NotBlank @Size(max = 255) String name, @NotBlank @Size(max = 255) String description) {}

    public record ProductRequest(
            @NotNull UUID categoryId,
            @NotBlank @Size(max = 255) String name,
            @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal price,
            @NotNull @PositiveOrZero Integer stock,
            @NotNull ProductStatus status
    ) {}

    public record ResourceId(UUID id) {}
}
