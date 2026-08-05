package fauzanyusuf.restapiinitialize.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class EmployeeControllerTests {

  @Autowired private RestTestClient client;

  @Test
  void createEmployeeShouldReturnCreatedWithId() {
    client
        .post()
        .uri("/employees")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"Joshua","lastName":"Suherman","role":"Superman"}
                        """)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.id")
        .exists()
        .jsonPath("$.firstName")
        .isEqualTo("Joshua")
        .jsonPath("$.lastName")
        .isEqualTo("Suherman")
        .jsonPath("$.name")
        .isEqualTo("Joshua Suherman")
        .jsonPath("$.role")
        .isEqualTo("Superman")
        .jsonPath("$._links.self.href")
        .value(
            href ->
                assertTrue(
                    href.toString().matches("http://localhost:\\d+/employees/\\d+"),
                    "self link should point to the created employee, but was: " + href))
        .jsonPath("$._links.employees.href")
        .value(
            href ->
                assertTrue(
                    href.toString().endsWith("/employees{?role}"),
                    "collection link should stay templated, but was: " + href));
  }

  @Test
  void createdEmployeeShouldAppearInCollection() {
    client
        .post()
        .uri("/employees")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"Ayu","lastName":"Safitri","role":"Tester"}
                        """)
        .exchange()
        .expectStatus()
        .isCreated();

    String body =
        new String(
            client
                .get()
                .uri("/employees")
                .exchange()
                .expectStatus()
                .isOk()
                .returnResult()
                .getResponseBodyContent(),
            StandardCharsets.UTF_8);

    List<String> names = JsonPath.read(body, "$._embedded.employeeList[*].name");
    assertTrue(names.contains("Ayu Safitri"), "created employee should be in the collection");
  }

  @Test
  void getEmployeeNotFoundShouldReturnProblemDetail() {
    client
        .get()
        .uri("/employees/{id}", 999999L)
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(404)
        .jsonPath("$.title")
        .isEqualTo("Not Found")
        .jsonPath("$.detail")
        .isEqualTo("Employee not found with id 999999");
  }

  @Test
  void replaceEmployeeShouldUpdateAllFields() {
    Integer id = createEmployee("Rina", "Melati", "Analyst");

    client
        .put()
        .uri("/employees/{id}", id)
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"Rina","lastName":"Melati Putri","role":"Senior Analyst"}
                        """)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.firstName")
        .isEqualTo("Rina")
        .jsonPath("$.lastName")
        .isEqualTo("Melati Putri")
        .jsonPath("$.name")
        .isEqualTo("Rina Melati Putri")
        .jsonPath("$.role")
        .isEqualTo("Senior Analyst");
  }

  @Test
  void replaceEmployeeWithUnknownIdShouldReturnCreatedWithLocation() {
    client
        .put()
        .uri("/employees/{id}", 999888L)
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"Dewi","lastName":"Anggraini","role":"Intern"}
                        """)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectHeader()
        .exists("Location")
        .expectBody()
        .jsonPath("$.id")
        .exists()
        .jsonPath("$.firstName")
        .isEqualTo("Dewi")
        .jsonPath("$.lastName")
        .isEqualTo("Anggraini")
        .jsonPath("$.role")
        .isEqualTo("Intern");
  }

  @Test
  void createEmployeeWithBlankFieldsShouldReturnBadRequest() {
    client
        .post()
        .uri("/employees")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"","lastName":"","role":""}
                        """)
        .exchange()
        .expectStatus()
        .isBadRequest();
  }

  @Test
  void deleteEmployeeShouldReturnNoContent() {
    Integer id = createEmployee("Budi", "Santoso", "Manager");

    client.delete().uri("/employees/{id}", id).exchange().expectStatus().isNoContent();
  }

  @Test
  void deleteEmployeeNotFoundShouldReturnProblemDetail() {
    client
        .delete()
        .uri("/employees/{id}", 999999L)
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(404)
        .jsonPath("$.title")
        .isEqualTo("Not Found")
        .jsonPath("$.detail")
        .isEqualTo("Employee not found with id 999999");
  }

  @Test
  void createEmployeeShouldPersistAddress() {
    client
        .post()
        .uri("/employees")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"Sari","lastName":"Dewi","role":"Designer","address":"Jl. Melati No. 5"}
                        """)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.address")
        .isEqualTo("Jl. Melati No. 5");
  }

  @Test
  void replaceEmployeeShouldUpdateAddress() {
    Integer id = createEmployee("Rudi", "Hartono", "Analyst");

    client
        .put()
        .uri("/employees/{id}", id)
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"firstName":"Rudi","lastName":"Hartono","role":"Analyst","address":"Jl. Kenanga No. 9"}
                        """)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.address")
        .isEqualTo("Jl. Kenanga No. 9");
  }

  @Test
  void employeeListShouldBePaged() {
    createEmployee("Paged", "Employee", "Tester");

    client
        .get()
        .uri("/employees")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.page.number")
        .isEqualTo(0)
        .jsonPath("$.page.size")
        .isEqualTo(20)
        .jsonPath("$._links.self.href")
        .exists()
        .jsonPath("$._embedded.employeeList")
        .isArray();
  }

  @Test
  void employeeListShouldFilterByRole() {
    createEmployee("Zizi", "Zahra", "UniqueRoleA");

    client
        .get()
        .uri("/employees?role=UniqueRoleA")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$._embedded.employeeList.length()")
        .isEqualTo(1)
        .jsonPath("$._embedded.employeeList[0].role")
        .isEqualTo("UniqueRoleA");
  }

  @Test
  void employeeListShouldSortByRoleDescending() {
    createEmployee("A", "B", "AlphaRole");
    createEmployee("C", "D", "BravoRole");
    createEmployee("E", "F", "CharlieRole");

    String body =
        new String(
            client
                .get()
                .uri("/employees?sort=role,desc&size=100")
                .exchange()
                .expectStatus()
                .isOk()
                .returnResult()
                .getResponseBodyContent(),
            StandardCharsets.UTF_8);

    List<String> roles = JsonPath.read(body, "$._embedded.employeeList[*].role");
    assertFalse(roles.isEmpty(), "expected at least one employee");
    for (int i = 1; i < roles.size(); i++) {
      assertTrue(
          roles.get(i - 1).compareTo(roles.get(i)) >= 0,
          "roles should be sorted descending: " + roles);
    }
  }

  @Test
  void employeeListWithUnknownSortPropertyShouldReturnBadRequest() {
    client
        .get()
        .uri("/employees?sort=name,asc")
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(400)
        .jsonPath("$.title")
        .isEqualTo("Bad Request")
        .jsonPath("$.detail")
        .value(
            detail -> {
              String message = detail.toString();
              assertTrue(
                  message.contains("'name'"),
                  "detail should mention the offending property, but was: " + message);
              for (String property : List.of("id", "firstName", "lastName", "role", "address")) {
                assertTrue(
                    message.contains(property),
                    "detail should list '" + property + "' as allowed, but was: " + message);
              }
            });
  }

  @Test
  void employeeListWithNestedSortPathOnNonAssociationShouldReturnBadRequest() {
    client
        .get()
        .uri("/employees?sort=role.id,asc")
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(400);
  }

  @Test
  void employeeListWithInvalidSortDirectionShouldReturnBadRequest() {
    client
        .get()
        .uri("/employees?sort=id,foo")
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(400);
  }

  @Test
  void employeeListShouldSupportMultipleSortProperties() {
    client
        .get()
        .uri("/employees?sort=firstName,asc&sort=role,desc&size=5")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$._embedded.employeeList")
        .isArray();
  }

  private Integer createEmployee(String firstName, String lastName, String role) {
    byte[] body =
        client
            .post()
            .uri("/employees")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                """
                        {"firstName":"%s","lastName":"%s","role":"%s"}
                        """
                    .formatted(firstName, lastName, role))
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult()
            .getResponseBodyContent();
    return JsonPath.read(new String(body, StandardCharsets.UTF_8), "$.id");
  }
}
