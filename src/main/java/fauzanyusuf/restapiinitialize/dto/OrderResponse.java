package fauzanyusuf.restapiinitialize.dto;

import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "orderList")
public record OrderResponse(Long id, String description, Status status) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getDescription(), order.getStatus());
    }
}
