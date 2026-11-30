package ma.enset.commandes.customer.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import ma.enset.commandes.customer.contracts.CustomerRegistered;

import java.util.UUID;

@Entity
public class CustomerView {
    @Id
    private UUID id;
    private String name;
    private String address;
    private String email;
    private String phone;

    protected CustomerView() {}

    public CustomerView(CustomerRegistered event) {
        id = event.id();
        name = event.name();
        address = event.address();
        email = event.email();
        phone = event.phone();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
