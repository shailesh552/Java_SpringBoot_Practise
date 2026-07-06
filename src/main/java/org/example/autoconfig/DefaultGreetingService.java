package org.example.autoconfig;

/**
 * The DEFAULT implementation provided by auto-configuration.
 *
 * Notice: this class has NO @Component annotation.
 * It is NOT picked up by component-scan on its own.
 * It only becomes a bean when GreetingAutoConfiguration explicitly registers it
 * — and only when no other GreetingService bean already exists.
 */
public class DefaultGreetingService implements GreetingService {

    private final String message;

    // The message is injected from GreetingProperties by the auto-config class.
    public DefaultGreetingService(String message) {
        this.message = message;
    }

    @Override
    public String greet(String name) {
        return "[AUTO-CONFIGURED DEFAULT] " + message + ", " + name + "!";
    }
}
