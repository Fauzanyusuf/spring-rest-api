package fauzanyusuf.restapiinitialize.service;

import fauzanyusuf.restapiinitialize.dto.EmployeeRequest;
import fauzanyusuf.restapiinitialize.entity.Employee;
import fauzanyusuf.restapiinitialize.exception.EmployeeNotFoundException;
import fauzanyusuf.restapiinitialize.repository.EmployeeRepository;
import fauzanyusuf.restapiinitialize.validation.SortPropertyValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

  private final EmployeeRepository repository;
  private final SortPropertyValidator sortPropertyValidator;

  public EmployeeService(
      EmployeeRepository repository, SortPropertyValidator sortPropertyValidator) {
    this.repository = repository;
    this.sortPropertyValidator = sortPropertyValidator;
  }

  public Page<Employee> findAll(Pageable pageable, String role) {
    sortPropertyValidator.validate(pageable, Employee.class, "employees");
    return role == null
        ? repository.findAll(pageable)
        : repository.findByRoleContainingIgnoreCase(role, pageable);
  }

  @Transactional
  public Employee create(EmployeeRequest request) {
    return repository.save(
        new Employee(request.firstName(), request.lastName(), request.role(), request.address()));
  }

  public Employee findById(Long id) {
    return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
  }

  @Transactional
  public EmployeeReplaceResult replace(Long id, EmployeeRequest request) {
    Employee existingEmployee = repository.findById(id).orElse(null);

    if (existingEmployee != null) {
      existingEmployee.setFirstName(request.firstName());
      existingEmployee.setLastName(request.lastName());
      existingEmployee.setRole(request.role());
      existingEmployee.setAddress(request.address());
    }

    Employee saved =
        repository.save(
            existingEmployee != null
                ? existingEmployee
                : new Employee(
                    request.firstName(), request.lastName(), request.role(), request.address()));

    return new EmployeeReplaceResult(saved, existingEmployee == null);
  }

  @Transactional
  public void delete(Long id) {
    repository.delete(findById(id));
  }
}
