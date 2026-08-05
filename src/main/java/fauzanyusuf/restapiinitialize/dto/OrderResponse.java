package fauzanyusuf.restapiinitialize.dto;

import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "orderList")
@Schema(name = "OrderResponse", description = "Order data returned by the API")
public record OrderResponse(
    @Schema(description = "Order ID", example = "1") Long id,
    @Schema(description = "Order Description", example = "MacBook Pro") String description,
    @Schema(description = "Order Status", example = "IN_PROGRESS") Status status) {

  public static OrderResponse from(Order order) {
    return new OrderResponse(order.getId(), order.getDescription(), order.getStatus());
  }
}
