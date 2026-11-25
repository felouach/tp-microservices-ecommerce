package ma.tp.ecommerce.billing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "bills")
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "bill_lines", joinColumns = @JoinColumn(name = "bill_id"))
    @OrderColumn(name = "line_number")
    private List<BillLine> lines = new ArrayList<>();

    protected Bill() {
    }

    public Bill(Long customerId, Instant createdAt, List<BillLine> lines) {
        this.customerId = customerId;
        this.createdAt = createdAt;
        this.lines.addAll(lines);
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<BillLine> getLines() {
        return List.copyOf(lines);
    }

    public BigDecimal total() {
        return lines.stream().map(BillLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
