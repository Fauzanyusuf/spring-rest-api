package fauzanyusuf.restapiinitialize.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class OpenApiDocsTests {

  @Autowired private RestTestClient client;

  @Test
  void apiDocsShouldExposeOpenApi3Spec() {
    byte[] body =
        client
            .get()
            .uri("/v3/api-docs")
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult()
            .getResponseBodyContent();

    String json = new String(body, StandardCharsets.UTF_8);
    assertEquals("3.1.0", JsonPath.read(json, "$.openapi"));
    assertEquals("Rest API Initialize", JsonPath.read(json, "$.info.title"));
    assertTrue(
        JsonPath.read(json, "$.paths./employees").toString().contains("get"),
        "employee paths should be documented");
    assertTrue(
        JsonPath.read(json, "$.paths./orders/{id}/complete").toString().contains("put"),
        "order complete path should be documented");
  }
}
