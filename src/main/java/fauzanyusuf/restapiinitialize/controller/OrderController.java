package fauzanyusuf.restapiinitialize.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import fauzanyusuf.restapiinitialize.dto.OrderRequest;
import fauzanyusuf.restapiinitialize.dto.OrderResponse;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import fauzanyusuf.restapiinitialize.exception.OrderConflictException;
import fauzanyusuf.restapiinitialize.exception.OrderNotFoundException;
import fauzanyusuf.restapiinitialize.repository.OrderRepository;
import fauzanyusuf.restapiinitialize.validation.SortPropertyValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Order", description = "Order Status Management Operations")
@RestController
@RequestMapping("/orders")
class OrderController {

  private final OrderRepository orderRepository;
  private final OrderModelAssembler assembler;
  private final SortPropertyValidator sortPropertyValidator;

  OrderController(
      OrderRepository orderRepository,
      OrderModelAssembler assembler,
      SortPropertyValidator sortPropertyValidator) {
    this.orderRepository = orderRepository;
    this.assembler = assembler;
    this.sortPropertyValidator = sortPropertyValidator;
  }

  @GetMapping
  @Operation(
      summary = "Take all orders",
      description =
          "Returns a pageable list of all orders along with navigation links. "
              + "Filter by exact status. "
              + "Sortable properties are the order's persistent fields (id, description, status).")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "The order list was successfully retrieved"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid status or sort parameter",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  PagedModel<EntityModel<OrderResponse>> all(
      @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable,
      @Parameter(description = "Filter orders by exact status", example = "IN_PROGRESS")
          @RequestParam(required = false)
          Status status,
      @Parameter(hidden = true) PagedResourcesAssembler<Order> pagedAssembler) {

    sortPropertyValidator.validate(pageable, Order.class, "orders");

    Page<Order> ordersPage =
        status == null
            ? orderRepository.findAll(pageable)
            : orderRepository.findByStatus(status, pageable);

    return pagedAssembler.toModel(ordersPage, assembler);
  }

  @GetMapping("/{id}")
  @Operation(
      summary = "Retrieve an order by ID",
      description = "Retrieves order data for the specified ID.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Order found"),
        @ApiResponse(
            responseCode = "404",
            description = "Order not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  EntityModel<OrderResponse> one(
      @Parameter(description = "Order ID", example = "1") @PathVariable Long id) {
    Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

    return assembler.toModel(order);
  }

  @PostMapping
  @Operation(
      summary = "Create a new order",
      description = "Create a new order with an initial status of IN_PROGRESS.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "The order was successfully placed",
            headers = @Header(name = "Location", description = "Link to the created order")),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request body (required field is empty)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  ResponseEntity<EntityModel<OrderResponse>> newOrder(@Valid @RequestBody OrderRequest request) {

    Order saved = orderRepository.save(new Order(request.description(), Status.IN_PROGRESS));

    return ResponseEntity.created(
            linkTo(methodOn(OrderController.class).one(saved.getId())).toUri())
        .body(assembler.toModel(saved));
  }

  @PutMapping("/{id}/complete")
  @Operation(
      summary = "Complete the order",
      description =
          "Change the order status to COMPLETED. Only orders with the IN_PROGRESS status can be completed.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "The order was successfully completed"),
        @ApiResponse(
            responseCode = "404",
            description = "Order not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(
            responseCode = "409",
            description = "The order is not currently in the IN_PROGRESS status",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  ResponseEntity<EntityModel<OrderResponse>> complete(
      @Parameter(description = "Order ID", example = "1") @PathVariable Long id) {

    Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

    if (order.getStatus() != Status.IN_PROGRESS) {
      throw new OrderConflictException(
          "You can't complete an order that is in the " + order.getStatus() + " status");
    }

    order.setStatus(Status.COMPLETED);
    return ResponseEntity.ok(assembler.toModel(orderRepository.save(order)));
  }

  @DeleteMapping("/{id}/cancel")
  @Operation(
      summary = "Cancel order",
      description =
          "Change the order status to CANCELLED. Only orders with the IN_PROGRESS status can be canceled.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "The order was successfully canceled"),
        @ApiResponse(
            responseCode = "404",
            description = "Order not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(
            responseCode = "409",
            description = "The order is not currently in the IN_PROGRESS status",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  ResponseEntity<EntityModel<OrderResponse>> cancel(
      @Parameter(description = "Order ID", example = "1") @PathVariable Long id) {

    Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

    if (order.getStatus() != Status.IN_PROGRESS) {
      throw new OrderConflictException(
          "You can't cancel an order that is in the " + order.getStatus() + " status");
    }

    order.setStatus(Status.CANCELLED);
    return ResponseEntity.ok(assembler.toModel(orderRepository.save(order)));
  }
}
