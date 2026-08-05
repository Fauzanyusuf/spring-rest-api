package fauzanyusuf.restapiinitialize.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import fauzanyusuf.restapiinitialize.dto.EmployeeResponse;
import fauzanyusuf.restapiinitialize.entity.Employee;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class EmployeeModelAssembler
    implements RepresentationModelAssembler<Employee, EntityModel<EmployeeResponse>> {

  @Override
  public EntityModel<EmployeeResponse> toModel(Employee employee) {
    return EntityModel.of(
        EmployeeResponse.from(employee),
        linkTo(methodOn(EmployeeController.class).one(employee.getId())).withSelfRel(),
        linkTo(methodOn(EmployeeController.class).all(Pageable.unpaged(), null, null))
            .withRel("employees"));
  }
}
