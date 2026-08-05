package fauzanyusuf.restapiinitialize.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
public class Employee {

  private @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
  private String firstName;
  private String lastName;
  private String role;
  private String address;

  public Employee(String firstName, String lastName, String role) {
    this.firstName = firstName;
    this.lastName = lastName;
    this.role = role;
  }

  public Employee(String firstName, String lastName, String role, String address) {
    this.firstName = firstName;
    this.lastName = lastName;
    this.role = role;
    this.address = address;
  }

  public String getName() {
    return firstName + " " + lastName;
  }
}
