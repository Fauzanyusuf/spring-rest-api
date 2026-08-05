package fauzanyusuf.restapiinitialize.dto;

import fauzanyusuf.restapiinitialize.entity.Employee;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "employeeList")
public record EmployeeResponse(
    Long id, String firstName, String lastName, String name, String role) {

  public static EmployeeResponse from(Employee employee) {
    return new EmployeeResponse(
        employee.getId(),
        employee.getFirstName(),
        employee.getLastName(),
        employee.getName(),
        employee.getRole());
  }
}
