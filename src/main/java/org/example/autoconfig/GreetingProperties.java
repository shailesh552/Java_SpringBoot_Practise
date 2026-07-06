package org.example.autoconfig;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @ConfigurationProperties binds application.properties entries to Java fields.
 *
 * All properties that start with "greeting." are automatically mapped here:
 *
 *   greeting.message  → this.message
 *   greeting.enabled  → this.enabled
 *
 * This is type-safe configuration — no manual @Value("${greeting.message}") needed.
 * Spring Boot validates the values and gives clear error messages on misconfiguration.
 */
@ConfigurationProperties(prefix = "greeting")
public class GreetingProperties {

    /** The greeting message. Bound from: greeting.message=... */
    private String message = "Hello";  // default value if not set in application.properties

    /** Whether the greeting feature is enabled. Bound from: greeting.enabled=... */
    private boolean enabled = true;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
