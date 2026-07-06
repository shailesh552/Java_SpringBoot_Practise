package org.example.autoconfig;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller to observe the auto-configuration in action.
 *
 * Spring injects whichever GreetingService bean exists in the context.
 * The controller does NOT know (or care) whether it is the auto-configured
 * default or your own custom one — that is the power of auto-configuration.
 *
 * Endpoints:
 *   GET /greet?name=World   → calls greetingService.greet("World")
 *   GET /greet              → uses "Stranger" as the default name
 */
@RestController
public class GreetingController {

    // Spring auto-wires whichever GreetingService bean is in the context.
    private final GreetingService greetingService;

    public GreetingController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @GetMapping("/greet")
    public String greet(@RequestParam(defaultValue = "Stranger") String name) {
        return greetingService.greet(name);
    }
}
