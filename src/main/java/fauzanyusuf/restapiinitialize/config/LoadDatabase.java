package fauzanyusuf.restapiinitialize.config;

import fauzanyusuf.restapiinitialize.entity.Employee;
import fauzanyusuf.restapiinitialize.entity.Order;
import fauzanyusuf.restapiinitialize.entity.Status;
import fauzanyusuf.restapiinitialize.repository.EmployeeRepository;
import fauzanyusuf.restapiinitialize.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class LoadDatabase {

  @Bean
  CommandLineRunner initDatabase(
      EmployeeRepository employeeRepository, OrderRepository orderRepository) {
    return _ -> {
      upsertEmployee(employeeRepository, "Fauzan", "Yusuf", "Developer");
      upsertEmployee(employeeRepository, "Resti", "Meita Julismiar", "Administrator");

      log.info("=== Employees ===");
      employeeRepository.findAll().forEach(employee -> log.info("{}", employee));

      upsertOrder(orderRepository, "MacBook Pro", Status.COMPLETED);
      upsertOrder(orderRepository, "iPhone Pro", Status.IN_PROGRESS);
      upsertOrder(orderRepository, "Samsung Fold Ultra", Status.CANCELLED);

      log.info("=== Orders ===");
      orderRepository.findAll().forEach(order -> log.info("{}", order));
    };
  }

  private void upsertEmployee(
      EmployeeRepository repository, String firstName, String lastName, String role) {
    if (!repository.existsByFirstNameAndLastName(firstName, lastName)) {
      repository.save(new Employee(firstName, lastName, role));
    }
  }

  private void upsertOrder(OrderRepository repository, String description, Status status) {
    if (!repository.existsByDescription(description)) {
      repository.save(new Order(description, status));
    }
  }
}
