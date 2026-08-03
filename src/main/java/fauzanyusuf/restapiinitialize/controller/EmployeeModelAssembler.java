package fauzanyusuf.restapiinitialize.controller;

import fauzanyusuf.restapiinitialize.dto.EmployeeResponse;
import fauzanyusuf.restapiinitialize.entity.Employee;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class EmployeeModelAssembler implements RepresentationModelAssembler<Employee, EntityModel<EmployeeResponse>> {

    @Override
    public EntityModel<EmployeeResponse> toModel(Employee employee) {
        return EntityModel.of(EmployeeResponse.from(employee),

                linkTo(methodOn(EmployeeController.class).one(employee.getId())).withSelfRel(),

                linkTo(methodOn(EmployeeController.class).all()).withRel("employees")
        );
    }
}
