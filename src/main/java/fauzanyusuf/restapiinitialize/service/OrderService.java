package fauzanyusuf.restapiinitialize.service;

import fauzanyusuf.restapiinitialize.dto.OrderRequest;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import fauzanyusuf.restapiinitialize.exception.OrderConflictException;
import fauzanyusuf.restapiinitialize.exception.OrderNotFoundException;
import fauzanyusuf.restapiinitialize.repository.OrderRepository;
import fauzanyusuf.restapiinitialize.validation.SortPropertyValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderService {

  private final OrderRepository repository;
  private final SortPropertyValidator sortPropertyValidator;

  public OrderService(OrderRepository repository, SortPropertyValidator sortPropertyValidator) {
    this.repository = repository;
    this.sortPropertyValidator = sortPropertyValidator;
  }

  public Page<Order> findAll(Pageable pageable, Status status) {
    sortPropertyValidator.validate(pageable, Order.class, "orders");
    return status == null
        ? repository.findAll(pageable)
        : repository.findByStatus(status, pageable);
  }

  public Order findById(Long id) {
    return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
  }

  @Transactional
  public Order create(OrderRequest request) {
    return repository.save(new Order(request.description(), Status.IN_PROGRESS));
  }

  @Transactional
  public Order complete(Long id) {
    return transition(id, Status.COMPLETED, "complete");
  }

  @Transactional
  public Order cancel(Long id) {
    return transition(id, Status.CANCELLED, "cancel");
  }

  private Order transition(Long id, Status targetStatus, String action) {
    Order order = findById(id);

    if (order.getStatus() != Status.IN_PROGRESS) {
      throw new OrderConflictException(
          "You can't " + action + " an order that is in the " + order.getStatus() + " status");
    }

    order.setStatus(targetStatus);
    return repository.save(order);
  }
}
