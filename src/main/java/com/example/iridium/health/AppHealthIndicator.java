package com.example.iridium.health;

import io.iridium4j.actuator.health.Health;
import io.iridium4j.actuator.health.HealthIndicator;
import io.iridium4j.actuator.health.HealthIndicatorHandler;
import com.example.iridium.config.AppConfig;

/**
 * Example custom Actuator health indicator.
 */
@HealthIndicator
public final class AppHealthIndicator implements HealthIndicatorHandler {

  private final AppConfig config;

  /**
   * Creates the health indicator.
   *
   * @param config application configuration properties
   */
  public AppHealthIndicator(final AppConfig config) {
    this.config = config;
  }

  @Override
  public Health health() {
    return Health.up().withDetail("greeting", this.config.greeting());
  }
}
