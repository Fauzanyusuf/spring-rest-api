package fauzanyusuf.restapiinitialize.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fauzanyusuf.restapiinitialize.dto.EmployeeRequest;
import fauzanyusuf.restapiinitialize.entity.Employee;
import fauzanyusuf.restapiinitialize.exception.EmployeeNotFoundException;
import fauzanyusuf.restapiinitialize.repository.EmployeeRepository;
import fauzanyusuf.restapiinitialize.validation.SortPropertyValidator;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class EmployeeServiceTests {

  private final EmployeeRepository repository = org.mockito.Mockito.mock(EmployeeRepository.class);

  private final SortPropertyValidator sortPropertyValidator =
      org.mockito.Mockito.mock(SortPropertyValidator.class);

  private final EmployeeService service = new EmployeeService(repository, sortPropertyValidator);

  @Test
  void findAllWithoutRoleUsesFindAll() {
    Pageable pageable = PageRequest.of(0, 20);
    Page<Employee> page = new PageImpl<>(java.util.List.of(new Employee("A", "B", "C")));
    when(repository.findAll(pageable)).thenReturn(page);

    Page<Employee> result = service.findAll(pageable, null);

    assertEquals(page, result);
    verify(sortPropertyValidator).validate(pageable, Employee.class, "employees");
    verify(repository).findAll(pageable);
    verify(repository, never()).findByRoleContainingIgnoreCase(any(), any());
  }

  @Test
  void findAllWithRoleUsesRoleFilter() {
    Pageable pageable = PageRequest.of(0, 20);
    Page<Employee> page = new PageImpl<>(java.util.List.of(new Employee("A", "B", "Developer")));
    when(repository.findByRoleContainingIgnoreCase("Developer", pageable)).thenReturn(page);

    Page<Employee> result = service.findAll(pageable, "Developer");

    assertEquals(page, result);
    verify(sortPropertyValidator).validate(pageable, Employee.class, "employees");
    verify(repository).findByRoleContainingIgnoreCase("Developer", pageable);
    verify(repository, never()).findAll(pageable);
  }

  @Test
  void createBuildsAndSavesEmployee() {
    when(repository.save(any(Employee.class)))
        .thenAnswer(invocation -> invocation.getArgument(0, Employee.class));
    EmployeeRequest request = new EmployeeRequest("Fauzan", "Yusuf", "Developer", "Jakarta");

    Employee result = service.create(request);

    assertEquals("Fauzan", result.getFirstName());
    assertEquals("Yusuf", result.getLastName());
    assertEquals("Developer", result.getRole());
    assertEquals("Jakarta", result.getAddress());
    verify(repository).save(any(Employee.class));
  }

  @Test
  void findByIdReturnsEmployee() {
    Employee employee = new Employee("Fauzan", "Yusuf", "Developer");
    when(repository.findById(1L)).thenReturn(Optional.of(employee));

    assertEquals(employee, service.findById(1L));
  }

  @Test
  void findByIdThrowsWhenEmployeeDoesNotExist() {
    when(repository.findById(999L)).thenReturn(Optional.empty());

    EmployeeNotFoundException exception =
        assertThrows(EmployeeNotFoundException.class, () -> service.findById(999L));

    assertEquals("Employee not found with id 999", exception.getMessage());
  }

  @Test
  void replaceUpdatesExistingEmployeeAndReportsUpdate() {
    Employee employee = new Employee("Old", "Name", "Old Role", "Old Address");
    employee.setId(1L);
    EmployeeRequest request = new EmployeeRequest("New", "Name", "New Role", "New Address");
    when(repository.findById(1L)).thenReturn(Optional.of(employee));
    when(repository.save(employee)).thenReturn(employee);

    EmployeeReplaceResult result = service.replace(1L, request);

    assertFalse(result.created());
    assertEquals(employee, result.employee());
    assertEquals("New", employee.getFirstName());
    assertEquals("New Role", employee.getRole());
    assertEquals("New Address", employee.getAddress());
    verify(repository).save(employee);
  }

  @Test
  void replaceWithUnknownIdCreatesNewEmployeeAndReportsCreation() {
    EmployeeRequest request = new EmployeeRequest("New", "Employee", "Intern", "Bandung");
    when(repository.findById(99L)).thenReturn(Optional.empty());
    when(repository.save(any(Employee.class)))
        .thenAnswer(
            invocation -> {
              Employee employee = invocation.getArgument(0, Employee.class);
              employee.setId(100L);
              return employee;
            });

    EmployeeReplaceResult result = service.replace(99L, request);

    assertTrue(result.created());
    assertEquals(100L, result.employee().getId());
    assertEquals("New", result.employee().getFirstName());
    assertEquals("Bandung", result.employee().getAddress());
    verify(repository).save(any(Employee.class));
  }

  @Test
  void deleteFindsAndDeletesEmployee() {
    Employee employee = new Employee("Fauzan", "Yusuf", "Developer");
    when(repository.findById(1L)).thenReturn(Optional.of(employee));
    doNothing().when(repository).delete(employee);

    service.delete(1L);

    verify(repository).delete(employee);
  }
}
