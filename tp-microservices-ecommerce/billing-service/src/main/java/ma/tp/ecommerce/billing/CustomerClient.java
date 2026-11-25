package ma.tp.ecommerce.billing;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerClient {
    @GetMapping("/api/customers/{id}")
    Customer get(@PathVariable("id") Long id);

    record Customer(Long id, String name, String email) {
    }
}
