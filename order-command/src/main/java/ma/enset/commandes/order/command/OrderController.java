package ma.enset.commandes.order.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ma.enset.commandes.order.contracts.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final CommandGateway commands;
    private final RestClient customers;
    private final RestClient inventory;

    public OrderController(CommandGateway commands, RestClient.Builder builder,
                           @Value("${customer.query-url:http://localhost:8082}") String customerUrl,
                           @Value("${inventory.query-url:http://localhost:8084}") String inventoryUrl) {
        this.commands = commands;
        customers = builder.clone().baseUrl(customerUrl).build();
        inventory = builder.clone().baseUrl(inventoryUrl).build();
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<OrderId>> create(@Valid @RequestBody OrderRequest request) {
        try {
            customers.get().uri("/api/customers/{id}", request.customerId()).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound missingCustomer) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Client inconnu");
        }

        Map<UUID, Long> requestedQuantities = new HashMap<>();
        List<OrderLine> lines = request.lines().stream()
                .map(line -> resolveLine(line, requestedQuantities))
                .toList();
        UUID id = UUID.randomUUID();
        return commands.send(new PlaceOrder(id, request.customerId(), Instant.now(), request.deliveryDate(),
                        request.deliveryAddress(), lines))
                .thenApply(result -> ResponseEntity.created(URI.create("/api/orders/" + id)).body(new OrderId(id)));
    }

    @PatchMapping("/{id}/status")
    public CompletableFuture<ResponseEntity<Void>> changeStatus(@PathVariable UUID id,
                                                                 @Valid @RequestBody StatusRequest request) {
        return commands.send(new ChangeOrderStatus(id, request.status()))
                .thenApply(result -> ResponseEntity.noContent().build());
    }

    private OrderLine resolveLine(LineRequest request, Map<UUID, Long> requestedQuantities) {
        ProductQuote product;
        try {
            product = inventory.get().uri("/api/products/{id}", request.productId()).retrieve().body(ProductQuote.class);
        } catch (HttpClientErrorException.NotFound missingProduct) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Produit inconnu");
        }

        if (product == null || !"AVAILABLE".equals(product.status())) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Produit indisponible");
        }
        long requested = requestedQuantities.merge(request.productId(), request.quantity().longValue(), Long::sum);
        if (requested > product.stock()) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Quantité supérieure au stock disponible");
        }
        return new OrderLine(UUID.randomUUID(), request.productId(), request.quantity(), product.price(), request.discount());
    }

    public record OrderRequest(
            @NotNull UUID customerId,
            @NotNull @FutureOrPresent LocalDate deliveryDate,
            @NotBlank @Size(max = 255) String deliveryAddress,
            @NotEmpty List<@NotNull @Valid LineRequest> lines
    ) {}

    public record LineRequest(
            @NotNull UUID productId,
            @NotNull @Positive Integer quantity,
            @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal discount
    ) {}

    public record StatusRequest(@NotNull OrderStatus status) {}
    public record OrderId(UUID id) {}
    public record ProductQuote(BigDecimal price, int stock, String status) {}
}
