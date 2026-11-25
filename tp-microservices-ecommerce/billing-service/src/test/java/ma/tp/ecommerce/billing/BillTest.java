package ma.tp.ecommerce.billing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillTest {
    @Test
    void addsExactSubtotalsForAllLines() {
        Bill bill = new Bill(1L, Instant.EPOCH, List.of(
                new BillLine(1L, 2, new BigDecimal("190.00")),
                new BillLine(2L, 3, new BigDecimal("89.90"))
        ));

        assertEquals(new BigDecimal("649.70"), bill.total());
    }

    @Test
    void keepsItsOwnCopyOfTheLines() {
        List<BillLine> lines = new ArrayList<>(List.of(new BillLine(1L, 1, new BigDecimal("5.00"))));
        Bill bill = new Bill(1L, Instant.EPOCH, lines);

        lines.clear();

        assertEquals(1, bill.getLines().size());
        assertEquals(new BigDecimal("5.00"), bill.total());
    }
}
