package fauzanyusuf.restapiinitialize.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fauzanyusuf.restapiinitialize.dto.OrderRequest;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import fauzanyusuf.restapiinitialize.exception.OrderConflictException;
import fauzanyusuf.restapiinitialize.exception.OrderNotFoundException;
import fauzanyusuf.restapiinitialize.repository.OrderRepository;
import fauzanyusuf.restapiinitialize.validation.SortPropertyValidator;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class OrderServiceTests {

  private final OrderRepository repository = mock(OrderRepository.class);

  private final SortPropertyValidator sortPropertyValidator =
      Mockito.mock(SortPropertyValidator.class);

  private final OrderService service = new OrderService(repository, sortPropertyValidator);

  @Test
  void findAllWithoutStatusUsesFindAll() {
    Pageable pageable = PageRequest.of(0, 20);
    Page<Order> page = new PageImpl<>(java.util.List.of(new Order("Order", Status.IN_PROGRESS)));
    when(repository.findAll(pageable)).thenReturn(page);

    assertEquals(page, service.findAll(pageable, null));

    verify(sortPropertyValidator).validate(pageable, Order.class, "orders");
    verify(repository).findAll(pageable);
    verify(repository, never()).findByStatus(any(), any());
  }

  @Test
  void findAllWithStatusUsesStatusFilter() {
    Pageable pageable = PageRequest.of(0, 20);
    Page<Order> page = new PageImpl<>(java.util.List.of(new Order("Order", Status.COMPLETED)));
    when(repository.findByStatus(Status.COMPLETED, pageable)).thenReturn(page);

    assertEquals(page, service.findAll(pageable, Status.COMPLETED));

    verify(sortPropertyValidator).validate(pageable, Order.class, "orders");
    verify(repository).findByStatus(Status.COMPLETED, pageable);
    verify(repository, never()).findAll(pageable);
  }

  @Test
  void createStartsOrderInProgress() {
    when(repository.save(any(Order.class)))
        .thenAnswer(invocation -> invocation.getArgument(0, Order.class));

    Order result = service.create(new OrderRequest("MacBook Air"));

    assertEquals("MacBook Air", result.getDescription());
    assertEquals(Status.IN_PROGRESS, result.getStatus());
    verify(repository).save(any(Order.class));
  }

  @Test
  void findByIdReturnsOrder() {
    Order order = new Order("MacBook Air", Status.IN_PROGRESS);
    when(repository.findById(1L)).thenReturn(Optional.of(order));

    assertEquals(order, service.findById(1L));
  }

  @Test
  void findByIdThrowsWhenOrderDoesNotExist() {
    when(repository.findById(999L)).thenReturn(Optional.empty());

    OrderNotFoundException exception =
        assertThrows(OrderNotFoundException.class, () -> service.findById(999L));

    assertEquals("Could not find order with id 999", exception.getMessage());
  }

  @Test
  void completeChangesInProgressOrderToCompleted() {
    Order order = new Order("MacBook Air", Status.IN_PROGRESS);
    when(repository.findById(1L)).thenReturn(Optional.of(order));
    when(repository.save(order)).thenReturn(order);

    Order result = service.complete(1L);

    assertEquals(Status.COMPLETED, result.getStatus());
    verify(repository).save(order);
  }

  @Test
  void completeRejectsNonInProgressOrder() {
    Order order = new Order("MacBook Air", Status.COMPLETED);
    when(repository.findById(1L)).thenReturn(Optional.of(order));

    OrderConflictException exception =
        assertThrows(OrderConflictException.class, () -> service.complete(1L));

    assertEquals(
        "You can't complete an order that is in the COMPLETED status", exception.getMessage());
    verify(repository, never()).save(any(Order.class));
  }

  @Test
  void cancelChangesInProgressOrderToCancelled() {
    Order order = new Order("MacBook Air", Status.IN_PROGRESS);
    when(repository.findById(1L)).thenReturn(Optional.of(order));
    when(repository.save(order)).thenReturn(order);

    Order result = service.cancel(1L);

    assertEquals(Status.CANCELLED, result.getStatus());
    verify(repository).save(order);
  }

  @Test
  void cancelRejectsNonInProgressOrder() {
    Order order = new Order("MacBook Air", Status.CANCELLED);
    when(repository.findById(1L)).thenReturn(Optional.of(order));

    OrderConflictException exception =
        assertThrows(OrderConflictException.class, () -> service.cancel(1L));

    assertEquals(
        "You can't cancel an order that is in the CANCELLED status", exception.getMessage());
    verify(repository, never()).save(any(Order.class));
  }
}
