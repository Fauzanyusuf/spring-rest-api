package fauzanyusuf.restapiinitialize.payroll;


import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class LoadDatabase {

    @Bean
    CommandLineRunner initDatabase(EmployeeRepository employeeRepository, OrderRepository orderRepository) {
        return _ -> {
            employeeRepository.save(new Employee("Fauzan", "Yusuf", "Developer"));
            employeeRepository.save(new Employee("Resti", "Meita Julismiar", "Administrator"));

            log.info("=== Employees ===");
            employeeRepository.findAll().forEach(employee -> log.info("{}", employee));

            orderRepository.save(new Order("MacBook Pro", Status.COMPLETED));
            orderRepository.save(new Order("iPhone Pro", Status.IN_PROGRESS));
            orderRepository.save(new Order("Samsung Fold Ultra", Status.CANCELLED));

            log.info("=== Orders ===");
            orderRepository.findAll().forEach(order -> log.info("{}", order));


        };
    }

}
