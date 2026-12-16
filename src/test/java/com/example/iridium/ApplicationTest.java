package com.example.iridium;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cc.asylum.iridium.core.bean.BeanPool;
import cc.asylum.iridium.web.response.Response;
import cc.asylum.iridium.web.router.Request;
import cc.asylum.iridium.web.router.Router;
import com.example.iridium.model.GreetingResponse;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class ApplicationTest {

  @Test
  void greetingActuatorAndOpenApiEndpointsWork() throws Exception {
    BeanPool.initialize();
    final Router router = Router.load();

    final Response<?> defaultHello = router.dispatch(req("GET", "/api/hello", Map.of()));
    assertEquals(200, defaultHello.status());
    final GreetingResponse defaultBody =
        assertInstanceOf(GreetingResponse.class, defaultHello.body());
    assertEquals("Hello, world!", defaultBody.message());

    final Response<?> namedHello =
        router.dispatch(req("GET", "/api/hello", Map.of("name", List.of("Iridium"))));
    assertEquals(200, namedHello.status());
    final GreetingResponse namedBody =
        assertInstanceOf(GreetingResponse.class, namedHello.body());
    assertEquals("Hello, Iridium!", namedBody.message());

    final Response<?> health = router.dispatch(req("GET", "/actuator/health", Map.of()));
    assertEquals(200, health.status());

    final Response<?> info = router.dispatch(req("GET", "/actuator/info", Map.of()));
    assertEquals(200, info.status());

    final Response<?> metrics = router.dispatch(req("GET", "/actuator/metrics", Map.of()));
    assertEquals(200, metrics.status());

    final Response<?> openApi = router.dispatch(req("GET", "/api-docs/openapi.json", Map.of()));
    assertEquals(200, openApi.status());
    final String spec = assertInstanceOf(String.class, openApi.body());
    assertTrue(spec.contains("/api/hello"));
    assertTrue(spec.contains("Iridium Project API"));
  }

  private static Request req(
      final String method,
      final String path,
      final Map<String, List<String>> queryParams) {
    return new Request(method, path, Map.of(), queryParams, Map.of(), null);
  }
}
