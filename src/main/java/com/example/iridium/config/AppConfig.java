package com.example.iridium.config;

import cc.asylum.iridium.config.ConfigurationProperties;
import cc.asylum.iridium.config.Default;

/**
 * Application configuration properties bound from the {@code app} prefix.
 *
 * @param greeting the greeting prefix used by the example endpoint
 */
@ConfigurationProperties("app")
public record AppConfig(@Default("Hello") String greeting) {
}
