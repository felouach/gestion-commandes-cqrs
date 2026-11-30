package ma.enset.commandes.customer.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final Customers customers;

    public CustomerController(Customers customers) {
        this.customers = customers;
    }

    @GetMapping
    public Page<CustomerView> list(Pageable page) {
        return customers.findAll(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerView> find(@PathVariable UUID id) {
        return ResponseEntity.of(customers.findById(id));
    }
}
