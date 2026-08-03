package fauzanyusuf.restapiinitialize.controller;

import fauzanyusuf.restapiinitialize.dto.EmployeeRequest;
import fauzanyusuf.restapiinitialize.dto.EmployeeResponse;
import fauzanyusuf.restapiinitialize.entity.Employee;
import fauzanyusuf.restapiinitialize.exception.EmployeeNotFoundException;
import fauzanyusuf.restapiinitialize.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
class EmployeeController {

    private final EmployeeRepository repository;
    private final EmployeeModelAssembler assembler;

    EmployeeController(EmployeeRepository repository, EmployeeModelAssembler assembler) {
        this.repository = repository;
        this.assembler = assembler;
    }

    @GetMapping("/employees")
    CollectionModel<EntityModel<EmployeeResponse>> all() {

        List<EntityModel<EmployeeResponse>> employees = repository.findAll()
                .stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(employees,
                linkTo(methodOn(EmployeeController.class).all()).withSelfRel());
    }

    @PostMapping("/employees")
    ResponseEntity<EntityModel<EmployeeResponse>> newEmployee(@Valid @RequestBody EmployeeRequest request) {

        Employee saved = repository.save(new Employee(request.firstName(), request.lastName(), request.role()));

        EntityModel<EmployeeResponse> entityModel = assembler.toModel(saved);

        return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(entityModel);
    }

    @GetMapping("/employees/{id}")
    EntityModel<EmployeeResponse> one(@PathVariable Long id) {

        Employee employee = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        return assembler.toModel(employee);
    }

    @PutMapping("/employees/{id}")
    EntityModel<EmployeeResponse> replaceEmployee(@Valid @RequestBody EmployeeRequest request, @PathVariable Long id) {

        Employee updated = repository.findById(id)
                .map(employee -> {
                    employee.setFirstName(request.firstName());
                    employee.setLastName(request.lastName());
                    employee.setRole(request.role());

                    return repository.save(employee);
                })
                .orElseGet(() -> repository.save(new Employee(request.firstName(), request.lastName(), request.role())));

        return assembler.toModel(updated);
    }

    @DeleteMapping("/employees/{id}")
    void deleteEmployee(@PathVariable Long id) {
        repository.deleteById(id);
    }

}
