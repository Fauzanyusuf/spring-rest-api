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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Order", description = "Order Status Management Operations")
@RestController
@RequestMapping("/orders")
class OrderController {

  private final OrderRepository orderRepository;
  private final OrderModelAssembler assembler;

  OrderController(OrderRepository orderRepository, OrderModelAssembler assembler) {
    this.orderRepository = orderRepository;
    this.assembler = assembler;
  }

  @GetMapping
  @Operation(
      summary = "Take all orders",
      description = "Returns a list of all orders along with navigation links.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "The order list was successfully retrieved")
      })
  CollectionModel<EntityModel<OrderResponse>> all() {

    List<EntityModel<OrderResponse>> orders =
        orderRepository.findAll().stream().map(assembler::toModel).collect(Collectors.toList());

    return CollectionModel.of(orders, linkTo(methodOn(OrderController.class).all()).withSelfRel());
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
