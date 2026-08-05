package fauzanyusuf.restapiinitialize.controller;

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
class OrderControllerTests {

  @Autowired private RestTestClient client;

  @Test
  void createOrderShouldStartInProgress() {
    client
        .post()
        .uri("/orders")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                                {"description":"MacBook Air"}
                                """)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.id")
        .exists()
        .jsonPath("$.description")
        .isEqualTo("MacBook Air")
        .jsonPath("$.status")
        .isEqualTo("IN_PROGRESS")
        .jsonPath("$._links.complete.href")
        .exists()
        .jsonPath("$._links.cancel.href")
        .exists()
        .jsonPath("$._links.orders.href")
        .value(
            href ->
                assertTrue(
                    href.toString().endsWith("/orders{?status}"),
                    "collection link should stay templated, but was: " + href));
  }

  @Test
  void completeOrderShouldTransitionToCompleted() {
    Integer id = createOrder("iPhone 16");

    client
        .put()
        .uri("/orders/{id}/complete", id)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo("COMPLETED");
  }

  @Test
  void completeOrderNotInProgressShouldReturnConflict() {
    Integer id = createOrder("iPad Pro");
    client.put().uri("/orders/{id}/complete", id).exchange().expectStatus().isOk();

    client
        .put()
        .uri("/orders/{id}/complete", id)
        .exchange()
        .expectStatus()
        .isEqualTo(409)
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(409)
        .jsonPath("$.title")
        .isEqualTo("Conflict")
        .jsonPath("$.detail")
        .value(this::assertDetail);
  }

  @Test
  void cancelOrderShouldTransitionToCancelled() {
    Integer id = createOrder("Apple Watch");

    client
        .delete()
        .uri("/orders/{id}/cancel", id)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo("CANCELLED");
  }

  @Test
  void getOrderNotFoundShouldReturnProblemDetail() {
    client
        .get()
        .uri("/orders/{id}", 999999L)
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(404)
        .jsonPath("$.detail")
        .isEqualTo("Could not find order with id 999999");
  }

  @Test
  void orderListShouldFilterByStatus() {
    client
        .post()
        .uri("/orders")
        .contentType(MediaType.APPLICATION_JSON)
        .body(
            """
                        {"description":"Filter Test Order"}
                        """)
        .exchange()
        .expectStatus()
        .isCreated();

    byte[] body =
        client
            .get()
            .uri("/orders?status=IN_PROGRESS")
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult()
            .getResponseBodyContent();

    List<String> statuses =
        JsonPath.read(new String(body, StandardCharsets.UTF_8), "$._embedded.orderList[*].status");
    assertTrue(
        statuses.stream().allMatch("IN_PROGRESS"::equals),
        "all returned orders should be IN_PROGRESS: " + statuses);
  }

  @Test
  void orderListWithInvalidStatusShouldReturnBadRequest() {
    client.get().uri("/orders?status=NOT_A_STATUS").exchange().expectStatus().isBadRequest();
  }

  @Test
  void orderListShouldBePaged() {
    createOrder("Paged Order");

    client
        .get()
        .uri("/orders")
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
        .jsonPath("$._embedded.orderList")
        .isArray();
  }

  @Test
  void orderListWithUnknownSortPropertyShouldReturnBadRequest() {
    client
        .get()
        .uri("/orders?sort=name,asc")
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
              for (String property : List.of("id", "description", "status")) {
                assertTrue(
                    message.contains(property),
                    "detail should list '" + property + "' as allowed, but was: " + message);
              }
            });
  }

  @Test
  void orderListWithInvalidSortDirectionShouldReturnBadRequest() {
    client
        .get()
        .uri("/orders?sort=id,foo")
        .exchange()
        .expectStatus()
        .isBadRequest()
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(400);
  }

  private Integer createOrder(String description) {
    byte[] body =
        client
            .post()
            .uri("/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                """
                                        {"description":"%s"}
                                        """
                    .formatted(description))
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult()
            .getResponseBodyContent();
    return JsonPath.read(new String(body, StandardCharsets.UTF_8), "$.id");
  }

  private void assertDetail(Object detail) {
    if (!"You can't complete an order that is in the COMPLETED status".equals(detail)) {
      throw new AssertionError(
          "Expected detail '"
              + "You can't complete an order that is in the COMPLETED status"
              + "' but was '"
              + detail
              + "'");
    }
  }
}
