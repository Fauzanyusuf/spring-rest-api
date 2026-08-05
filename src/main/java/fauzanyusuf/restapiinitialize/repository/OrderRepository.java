package fauzanyusuf.restapiinitialize.repository;

import fauzanyusuf.restapiinitialize.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

  boolean existsByDescription(String description);
}
