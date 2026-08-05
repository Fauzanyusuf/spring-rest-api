package fauzanyusuf.restapiinitialize.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import fauzanyusuf.restapiinitialize.dto.EmployeeResponse;
import fauzanyusuf.restapiinitialize.entity.Employee;
import org.jspecify.annotations.NullMarked;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.UriTemplate;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
@NullMarked
public class EmployeeModelAssembler
    implements RepresentationModelAssembler<Employee, EntityModel<EmployeeResponse>> {

  @Override
  public EntityModel<EmployeeResponse> toModel(Employee employee) {
    return EntityModel.of(
        EmployeeResponse.from(employee),
        linkTo(methodOn(EmployeeController.class).one(employee.getId())).withSelfRel(),
        Link.of(UriTemplate.of(linkTo(EmployeeController.class).toUri() + "{?role}"), "employees"));
  }
}
