package fauzanyusuf.restapiinitialize.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import fauzanyusuf.restapiinitialize.dto.OrderResponse;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import org.jspecify.annotations.NullMarked;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.UriTemplate;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
@NullMarked
class OrderModelAssembler
    implements RepresentationModelAssembler<Order, EntityModel<OrderResponse>> {

  @Override
  public EntityModel<OrderResponse> toModel(Order order) {
    EntityModel<OrderResponse> orderModel =
        EntityModel.of(
            OrderResponse.from(order),
            linkTo(methodOn(OrderController.class).one(order.getId())).withSelfRel(),
            Link.of(UriTemplate.of(linkTo(OrderController.class).toUri() + "{?status}"), "orders"));

    if (order.getStatus() == Status.IN_PROGRESS) {

      orderModel.add(
          linkTo(methodOn(OrderController.class).cancel(order.getId())).withRel("cancel"));

      orderModel.add(
          linkTo(methodOn(OrderController.class).complete(order.getId())).withRel("complete"));
    }

    return orderModel;
  }
}
