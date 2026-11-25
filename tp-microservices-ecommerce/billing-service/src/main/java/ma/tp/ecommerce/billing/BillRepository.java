package ma.tp.ecommerce.billing;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillRepository extends JpaRepository<Bill, Long> {
    @Override
    @EntityGraph(attributePaths = "lines")
    Optional<Bill> findById(Long id);
}
