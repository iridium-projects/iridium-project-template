package com.example.iridium.health;

import io.iridium4j.actuator.health.Health;
import io.iridium4j.actuator.health.HealthIndicator;
import io.iridium4j.core.component.Component;
import com.example.iridium.config.AppConfig;

/**
 * Example custom Actuator health indicator.
 */
@Component
public final class AppHealthIndicator implements HealthIndicator {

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
    return Health.up().withDetail("greeting", config.greeting());
  }
}
