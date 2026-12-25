package com.example.iridium.config;

import io.iridium4j.config.ConfigurationProperties;
import io.iridium4j.config.Default;

/**
 * Application configuration properties bound from the {@code app} prefix.
 *
 * @param greeting the greeting prefix used by the example endpoint
 */
@ConfigurationProperties("app")
public record AppConfig(@Default("Hello") String greeting) {
}
