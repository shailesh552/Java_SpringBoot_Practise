package org.example.autoconfig;

/**
 * A simple service interface.
 *
 * Auto-configuration works by checking: "Is there already a bean of this type
 * in the ApplicationContext?"  If NOT → Spring Boot creates a default one.
 * If YES (user-defined) → Spring Boot backs off and uses yours instead.
 */
public interface GreetingService {
    String greet(String name);
}
