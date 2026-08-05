package fauzanyusuf.restapiinitialize.dto;

import fauzanyusuf.restapiinitialize.entity.Employee;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "employeeList")
@Schema(name = "EmployeeResponse", description = "Employee data returned by the API")
public record EmployeeResponse(
    @Schema(description = "Employee ID", example = "1") Long id,
    @Schema(description = "Employee's first name", example = "Fauzan") String firstName,
    @Schema(description = "Employee's last name", example = "Yusuf") String lastName,
    @Schema(description = "Employee's full name", example = "Fauzan Yusuf") String name,
    @Schema(description = "Employee position", example = "Developer") String role,
    @Schema(description = "Employee's address", example = "Jl. Merdeka No. 1") String address) {

  public static EmployeeResponse from(Employee employee) {
    return new EmployeeResponse(
        employee.getId(),
        employee.getFirstName(),
        employee.getLastName(),
        employee.getName(),
        employee.getRole(),
        employee.getAddress());
  }
}
