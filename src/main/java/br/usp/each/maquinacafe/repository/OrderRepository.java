package br.usp.each.maquinacafe.repository;
import br.usp.each.maquinacafe.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface OrderRepository extends JpaRepository<CoffeeOrder,Long> {
 List<CoffeeOrder> findByCreatedAtBetweenAndStatus(LocalDateTime start,LocalDateTime end,OrderStatus status);
}
