package fauzanyusuf.restapiinitialize.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Table(name = "CUSTOMER_ORDER")
public class Order {

  @Getter
  @Setter
  private @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;

  @Getter @Setter private String description;

  @Getter
  @Setter
  @Enumerated(EnumType.STRING)
  private Status status;

  public Order(String description, Status status) {
    this.description = description;
    this.status = status;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    Order order = (Order) o;
    return Objects.equals(id, order.id)
        && Objects.equals(description, order.description)
        && Objects.equals(status, order.status);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, description, status);
  }

  @Override
  public String toString() {
    return "Order{"
        + "id="
        + id
        + ", description='"
        + description
        + '\''
        + ", status="
        + status
        + '}';
  }
}
