package com.example.iridium.model;

import cc.asylum.iridium.serialization.Serializable;

/**
 * Serializable JSON response returned by the example greeting endpoint.
 *
 * @param message the formatted greeting message
 */
@Serializable
public record GreetingResponse(String message) {
}
