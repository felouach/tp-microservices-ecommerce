package ma.tp.ecommerce.billing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BillResponse(
        Long id,
        Instant createdAt,
        CustomerClient.Customer customer,
        List<Line> lines,
        BigDecimal total
) {
    public record Line(Long productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
    }
}
