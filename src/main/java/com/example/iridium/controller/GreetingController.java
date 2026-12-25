package com.example.iridium.controller;

import io.iridium4j.web.controller.RestController;
import io.iridium4j.web.controller.mapping.GET;
import io.iridium4j.web.controller.parameter.RequestParam;
import io.iridium4j.web.openapi.annotation.OpenApi;
import io.iridium4j.web.openapi.annotation.OpenApiOperation;
import io.iridium4j.web.openapi.annotation.OpenApiParameter;
import io.iridium4j.web.openapi.annotation.OpenApiResponse;
import io.iridium4j.web.openapi.annotation.OpenApiTag;
import io.iridium4j.web.response.Response;
import com.example.iridium.config.AppConfig;
import com.example.iridium.model.GreetingResponse;

/**
 * Example REST controller documented with OpenAPI annotations.
 */
@OpenApiTag(name = "Greetings", description = "Example endpoints demonstrating Iridium routing and OpenAPI.")
@RestController("/api")
public final class GreetingController {

  private final AppConfig config;

  /**
   * Creates the controller.
   *
   * @param config application configuration properties
   */
  public GreetingController(final AppConfig config) {
    this.config = config;
  }

  /**
   * Returns a greeting for the given name.
   *
   * @param name the name to greet, defaulting to {@code world}
   * @return the greeting response
   */
  @OpenApi({
      @OpenApiOperation(
          operationId = "hello",
          summary = "Greet a caller",
          description = "Returns a JSON greeting using the configured prefix.",
          tags = {"Greetings"},
          parameters = {
              @OpenApiParameter(
                  name = "name",
                  in = "query",
                  description = "Name to greet",
                  required = false,
                  example = "Iridium")
          },
          responses = @OpenApiResponse(
              code = "200",
              description = "Greeting returned successfully."))
  })
  @GET("/hello")
  public Response<GreetingResponse> hello(
      final @RequestParam(defaultValue = "world") String name) {
    return Response.ok(new GreetingResponse(config.greeting() + ", " + name + "!"));
  }
}
