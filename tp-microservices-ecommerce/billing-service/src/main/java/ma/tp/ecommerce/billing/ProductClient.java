package ma.tp.ecommerce.billing;

import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service")
public interface ProductClient {
    @GetMapping("/api/products/{id}")
    Product get(@PathVariable("id") Long id);

    record Product(Long id, String name, BigDecimal price, int availableQuantity) {
    }
}
