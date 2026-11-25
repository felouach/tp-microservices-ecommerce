package ma.tp.ecommerce.billing;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BillRequest(
        @NotNull @Positive Long customerId,
        @NotEmpty List<@NotNull @Valid Line> lines
) {
    public record Line(@NotNull @Positive Long productId, @Positive int quantity) {
    }
}
