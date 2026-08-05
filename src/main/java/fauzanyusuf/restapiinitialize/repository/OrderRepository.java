package fauzanyusuf.restapiinitialize.repository;

import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

  boolean existsByDescription(String description);

  Page<Order> findByStatus(Status status, Pageable pageable);
}
