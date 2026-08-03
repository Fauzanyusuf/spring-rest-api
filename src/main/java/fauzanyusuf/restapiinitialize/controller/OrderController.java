package fauzanyusuf.restapiinitialize.controller;

import fauzanyusuf.restapiinitialize.dto.OrderRequest;
import fauzanyusuf.restapiinitialize.dto.OrderResponse;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import fauzanyusuf.restapiinitialize.exception.OrderConflictException;
import fauzanyusuf.restapiinitialize.exception.OrderNotFoundException;
import fauzanyusuf.restapiinitialize.repository.OrderRepository;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
class OrderController {

    private final OrderRepository orderRepository;
    private final OrderModelAssembler assembler;

    OrderController(OrderRepository orderRepository, OrderModelAssembler assembler) {
        this.orderRepository = orderRepository;
        this.assembler = assembler;
    }

    @GetMapping("/orders")
    CollectionModel<EntityModel<OrderResponse>> all() {

        List<EntityModel<OrderResponse>> orders = orderRepository.findAll().stream().map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(orders,
                linkTo(methodOn(OrderController.class).all()).withSelfRel());
    }

    @GetMapping("/orders/{id}")
    EntityModel<OrderResponse> one(@PathVariable Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        return assembler.toModel(order);
    }

    @PostMapping("/orders")
    ResponseEntity<EntityModel<OrderResponse>> newOrder(@Valid @RequestBody OrderRequest request) {

        Order saved = orderRepository.save(new Order(request.description(), Status.IN_PROGRESS));

        return ResponseEntity.
                created(linkTo(methodOn(OrderController.class).one(saved.getId())).toUri()).body(assembler.toModel(saved));

    }

    @PutMapping("/orders/{id}/complete")
    ResponseEntity<EntityModel<OrderResponse>> complete(@PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() != Status.IN_PROGRESS) {
            throw new OrderConflictException("You can't complete an order that is in the " + order.getStatus() + " status");
        }

        order.setStatus(Status.COMPLETED);
        return ResponseEntity.ok(assembler.toModel(orderRepository.save(order)));
    }

    @DeleteMapping("/orders/{id}/cancel")
    ResponseEntity<EntityModel<OrderResponse>> cancel(@PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() != Status.IN_PROGRESS) {
            throw new OrderConflictException("You can't cancel an order that is in the " + order.getStatus() + " status");
        }

        order.setStatus(Status.CANCELLED);
        return ResponseEntity.ok(assembler.toModel(orderRepository.save(order)));
    }

}
