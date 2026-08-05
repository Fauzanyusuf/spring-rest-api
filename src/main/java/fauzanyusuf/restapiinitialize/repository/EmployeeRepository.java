package fauzanyusuf.restapiinitialize.repository;

import fauzanyusuf.restapiinitialize.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

  Page<Employee> findByRoleContainingIgnoreCase(String role, Pageable pageable);
}
