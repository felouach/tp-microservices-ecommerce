package ma.tp.ecommerce.billing;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BillingService {
    private final BillRepository bills;
    private final CustomerClient customers;
    private final ProductClient products;

    public BillingService(BillRepository bills, CustomerClient customers, ProductClient products) {
        this.bills = bills;
        this.customers = customers;
        this.products = products;
    }

    public BillResponse create(BillRequest request) {
        CustomerClient.Customer customer = lookup(
                () -> customers.get(request.customerId()), "Client", HttpStatus.UNPROCESSABLE_ENTITY);
        Map<Long, ProductClient.Product> catalog = new HashMap<>();
        List<BillLine> lines = request.lines().stream().map(line -> {
            ProductClient.Product product = catalog.computeIfAbsent(line.productId(), id ->
                    lookup(() -> products.get(id), "Produit", HttpStatus.UNPROCESSABLE_ENTITY));
            return new BillLine(line.productId(), line.quantity(), product.price());
        }).toList();
        Bill bill = bills.save(new Bill(request.customerId(), Instant.now(), lines));
        return response(bill, customer, catalog);
    }

    public BillResponse get(Long id) {
        Bill bill = bills.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable"));
        CustomerClient.Customer customer = lookup(
                () -> customers.get(bill.getCustomerId()), "Client", HttpStatus.BAD_GATEWAY);
        Map<Long, ProductClient.Product> catalog = new HashMap<>();
        for (BillLine line : bill.getLines()) {
            catalog.computeIfAbsent(line.getProductId(), productId ->
                    lookup(() -> products.get(productId), "Produit", HttpStatus.BAD_GATEWAY));
        }
        return response(bill, customer, catalog);
    }

    private static BillResponse response(
            Bill bill, CustomerClient.Customer customer, Map<Long, ProductClient.Product> catalog) {
        List<BillResponse.Line> lines = bill.getLines().stream()
                .map(line -> new BillResponse.Line(line.getProductId(),
                        catalog.get(line.getProductId()).name(), line.getQuantity(), line.getUnitPrice(),
                        line.subtotal()))
                .toList();
        return new BillResponse(bill.getId(), bill.getCreatedAt(), customer, lines, bill.total());
    }

    private static <T> T lookup(Supplier<T> request, String resource, HttpStatus missingStatus) {
        try {
            return request.get();
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(missingStatus, resource + " introuvable", exception);
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Service distant indisponible", exception);
        }
    }
}
