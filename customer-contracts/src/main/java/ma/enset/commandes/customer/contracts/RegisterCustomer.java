package ma.enset.commandes.customer.contracts;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record RegisterCustomer(
        @TargetAggregateIdentifier UUID id,
        @NotBlank String name,
        @NotBlank String address,
        @NotBlank @Email String email,
        @NotBlank String phone
) {}
