package ma.enset.commandes.order.query;

import jakarta.persistence.*;
import ma.enset.commandes.order.contracts.OrderLine;
import ma.enset.commandes.order.contracts.OrderPlaced;
import ma.enset.commandes.order.contracts.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
public class OrderView {
    @Id
    private UUID id;
    private UUID customerId;
    private Instant orderedAt;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @Column(precision = 30, scale = 2)
    private BigDecimal total;
    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn(name = "line_index")
    private List<OrderLineView> lines;

    protected OrderView() {}

    public OrderView(OrderPlaced event) {
        id = event.id();
        customerId = event.customerId();
        orderedAt = event.orderedAt();
        deliveryDate = event.deliveryDate();
        deliveryAddress = event.deliveryAddress();
        status = OrderStatus.CREATED;
        total = event.total();
        lines = event.lines().stream().map(OrderLineView::new).toList();
    }

    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public Instant getOrderedAt() { return orderedAt; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public List<OrderLineView> getLines() { return lines; }

    public void changeStatus(OrderStatus status) {
        this.status = status;
    }

    @Embeddable
    public static class OrderLineView {
        @Column(name = "line_id")
        private UUID id;
        private UUID productId;
        private int quantity;
        @Column(precision = 14, scale = 2)
        private BigDecimal unitPrice;
        @Column(precision = 5, scale = 2)
        private BigDecimal discount;

        protected OrderLineView() {}

        public OrderLineView(OrderLine line) {
            id = line.id();
            productId = line.productId();
            quantity = line.quantity();
            unitPrice = line.unitPrice();
            discount = line.discount();
        }

        public UUID getId() { return id; }
        public UUID getProductId() { return productId; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getDiscount() { return discount; }
    }
}
