package fauzanyusuf.restapiinitialize.controller;

import fauzanyusuf.restapiinitialize.dto.EmployeeRequest;
import fauzanyusuf.restapiinitialize.dto.EmployeeResponse;
import fauzanyusuf.restapiinitialize.entity.Employee;
import fauzanyusuf.restapiinitialize.service.EmployeeReplaceResult;
import fauzanyusuf.restapiinitialize.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Employee", description = "CRUD Operations for Employee Data")
@RestController
@RequestMapping("/employees")
class EmployeeController {

  private final EmployeeService service;
  private final EmployeeModelAssembler assembler;

  EmployeeController(EmployeeService service, EmployeeModelAssembler assembler) {
    this.service = service;
    this.assembler = assembler;
  }

  @GetMapping
  @Operation(
      summary = "Select all employees",
      description =
          "Return a pageable list of all employees along with navigation links. "
              + "Filter by role (partial, case-insensitive). "
              + "Sortable properties are the employee's persistent fields (id, firstName, lastName, role, address); "
              + "the computed name field cannot be used for sorting.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "The employee list was successfully retrieved"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid sort property or filter parameter",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  PagedModel<EntityModel<EmployeeResponse>> all(
      @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable,
      @Parameter(
              description = "Filter employees by role (partial, case-insensitive)",
              example = "Developer")
          @RequestParam(required = false)
          String role,
      @Parameter(hidden = true) PagedResourcesAssembler<Employee> pagedAssembler) {

    Page<Employee> employeesPage = service.findAll(pageable, role);
    return pagedAssembler.toModel(employeesPage, assembler);
  }

  @PostMapping
  @Operation(
      summary = "Create a new employee",
      description = "Create a new employee and restore the saved data.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "The employee has been successfully created",
            headers = @Header(name = "Location", description = "Link to the created employee")),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request body (required field is empty)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  ResponseEntity<EntityModel<EmployeeResponse>> newEmployee(
      @Valid @RequestBody EmployeeRequest request) {

    Employee saved = service.create(request);

    EntityModel<EmployeeResponse> entityModel = assembler.toModel(saved);

    return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
        .body(entityModel);
  }

  @GetMapping("/{id}")
  @Operation(
      summary = "Retrieve an employee by ID",
      description = "Retrieve employee data based on the given ID.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Employee found"),
        @ApiResponse(
            responseCode = "404",
            description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  EntityModel<EmployeeResponse> one(
      @Parameter(description = "Employee ID", example = "1") @PathVariable Long id) {

    return assembler.toModel(service.findById(id));
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Replace all employee data",
      description =
          "Update all employee fields. If the ID does not exist, a new employee will be created.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "The employee was successfully replaced"),
        @ApiResponse(
            responseCode = "201",
            description = "A new employee has been successfully created",
            headers = @Header(name = "Location", description = "Link to the created employee")),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request body (required field is empty)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  ResponseEntity<EntityModel<EmployeeResponse>> replaceEmployee(
      @Valid @RequestBody EmployeeRequest request,
      @Parameter(description = "Employee ID", example = "1") @PathVariable Long id) {

    EmployeeReplaceResult result = service.replace(id, request);
    Employee saved = result.employee();
    EntityModel<EmployeeResponse> entityModel = assembler.toModel(saved);

    if (result.created()) {
      return ResponseEntity.created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
          .body(entityModel);
    }

    return ResponseEntity.ok(entityModel);
  }

  @DeleteMapping("/{id}")
  @Operation(
      summary = "Delete employee",
      description = "Delete the employee with the specified ID.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "204",
            description = "The employee has been successfully deleted"),
        @ApiResponse(
            responseCode = "404",
            description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
      })
  ResponseEntity<Void> deleteEmployee(
      @Parameter(description = "Employee ID", example = "1") @PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
