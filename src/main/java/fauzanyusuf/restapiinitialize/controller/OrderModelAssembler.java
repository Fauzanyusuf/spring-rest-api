package fauzanyusuf.restapiinitialize.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import fauzanyusuf.restapiinitialize.dto.OrderResponse;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
class OrderModelAssembler
    implements RepresentationModelAssembler<Order, EntityModel<OrderResponse>> {

  @Override
  public EntityModel<OrderResponse> toModel(Order order) {
    EntityModel<OrderResponse> orderModel =
        EntityModel.of(
            OrderResponse.from(order),
            linkTo(methodOn(OrderController.class).one(order.getId())).withSelfRel(),
            linkTo(methodOn(OrderController.class).all(Pageable.unpaged(), null, null))
                .withRel("orders"));

    if (order.getStatus() == Status.IN_PROGRESS) {

      orderModel.add(
          linkTo(methodOn(OrderController.class).cancel(order.getId())).withRel("cancel"));

      orderModel.add(
          linkTo(methodOn(OrderController.class).complete(order.getId())).withRel("complete"));
    }

    return orderModel;
  }
}
