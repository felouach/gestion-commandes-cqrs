package ma.enset.commandes.order.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final Orders orders;

    public OrderController(Orders orders) {
        this.orders = orders;
    }

    @GetMapping
    public Page<OrderView> list(Pageable page) {
        return orders.findAll(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderView> find(@PathVariable UUID id) {
        return ResponseEntity.of(orders.findById(id));
    }
}
