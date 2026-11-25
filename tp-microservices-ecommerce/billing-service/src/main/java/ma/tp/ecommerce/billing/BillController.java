package ma.tp.ecommerce.billing;

import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bills")
public class BillController {
    private final BillingService billing;

    public BillController(BillingService billing) {
        this.billing = billing;
    }

    @PostMapping
    public ResponseEntity<BillResponse> create(@Valid @RequestBody BillRequest request) {
        BillResponse bill = billing.create(request);
        return ResponseEntity.created(URI.create("/bills/" + bill.id())).body(bill);
    }

    @GetMapping("/{id}")
    public BillResponse get(@PathVariable Long id) {
        return billing.get(id);
    }
}
