package ma.enset.commandes.customer.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ma.enset.commandes.customer.contracts.RegisterCustomer;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CommandGateway commands;

    public CustomerController(CommandGateway commands) {
        this.commands = commands;
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<CustomerId>> register(@Valid @RequestBody CustomerRequest request) {
        UUID id = UUID.randomUUID();
        return commands.send(new RegisterCustomer(id, request.name(), request.address(), request.email(), request.phone()))
                .thenApply(result -> ResponseEntity.created(URI.create("/api/customers/" + id))
                        .body(new CustomerId(id)));
    }

    public record CustomerRequest(
            @NotBlank @Size(max = 255) String name,
            @NotBlank @Size(max = 255) String address,
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(max = 255) String phone
    ) {}

    public record CustomerId(UUID id) {}
}
