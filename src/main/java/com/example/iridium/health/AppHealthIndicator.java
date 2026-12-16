package com.example.iridium.health;

import cc.asylum.iridium.actuator.health.Health;
import cc.asylum.iridium.actuator.health.HealthIndicator;
import cc.asylum.iridium.core.component.Component;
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
