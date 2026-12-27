package com.example.iridium;

import com.example.iridium.model.GreetingResponse;
import io.iridium4j.config.test.TestProperty;
import io.iridium4j.test.ApplicationTest;
import io.iridium4j.test.InjectBean;
import io.iridium4j.web.config.WebServerConfig;
import io.iridium4j.web.test.HttpTestClient;
import io.iridium4j.web.test.WebEnvironment;
import io.iridium4j.web.test.WebTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ApplicationTest
@WebTest(WebEnvironment.RANDOM_PORT)
final class GreetingTest {

  @InjectBean
  private WebServerConfig serverConfig;

  @InjectBean
  private HttpTestClient http;

  @Test
  void greetingActuatorAndOpenApiEndpointsWork() {
    assertTrue(this.serverConfig.port() > 0);

    final GreetingResponse defaultBody = this.http.get("/api/hello")
        .send()
        .expectOk()
        .expectContentType("application/json")
        .bodyAs(GreetingResponse.class);
    assertEquals("Hello, world!", defaultBody.message());

    final GreetingResponse namedBody = this.http.get("/api/hello")
        .query("name", "Iridium")
        .send()
        .expectOk()
        .expectContentType("application/json")
        .bodyAs(GreetingResponse.class);
    assertEquals("Hello, Iridium!", namedBody.message());

    this.http.get("/actuator/health").send().expectOk();
    this.http.get("/actuator/info").send().expectNotFound();
    this.http.get("/actuator/metrics").send().expectNotFound();

    this.http.get("/api-docs/openapi.json")
        .send()
        .expectOk()
        .expectContentType("application/json")
        .expectBodyContains("/api/hello")
        .expectBodyContains("Iridium Project API");
  }

  @Test
  @TestProperty(key = "iridium.actuator.info-enabled", value = "true")
  @TestProperty(key = "iridium.actuator.metrics-enabled", value = "true")
  void optInActuatorInfoAndMetricsEndpointsWork() {
    this.http.get("/actuator/health").send().expectOk();
    this.http.get("/actuator/info").send().expectOk();
    this.http.get("/actuator/metrics").send().expectOk();
  }
}
