package ma.enset.commandes.order.contracts;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public record OrderLine(UUID id, UUID productId, int quantity, BigDecimal unitPrice, BigDecimal discount) {
    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .multiply(BigDecimal.valueOf(100).subtract(discount))
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
