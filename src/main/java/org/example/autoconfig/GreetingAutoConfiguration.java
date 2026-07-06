package org.example.autoconfig;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ===== HOW SPRING BOOT AUTO-CONFIGURATION WORKS =====
 *
 * @SpringBootApplication on Main.java includes @EnableAutoConfiguration.
 * On startup, Spring Boot scans all JARs for a file named:
 *   META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
 * (Spring Boot 3.x; was META-INF/spring.factories in 2.x)
 *
 * Each line in that file names an auto-configuration class.
 * Spring Boot instantiates those classes and applies their @Bean methods —
 * BUT only if the @Conditional... conditions on them are met.
 *
 * In this example we simulate writing our own auto-configuration class.
 * It is picked up because it is inside the component-scan path (org.example.*).
 * A real library would register it in spring/AutoConfiguration.imports instead.
 *
 * KEY ANNOTATIONS DEMONSTRATED HERE:
 * ─────────────────────────────────────────────────────────────────────────────
 * @Configuration            → marks this as a source of @Bean definitions
 * @EnableConfigurationProperties → activates GreetingProperties so its fields
 *                              are bound from application.properties
 * @ConditionalOnProperty    → the whole config class is skipped unless
 *                              greeting.enabled=true (the default)
 * @ConditionalOnMissingBean → creates the DefaultGreetingService bean ONLY when
 *                              no other GreetingService bean exists in the context.
 *                              If you define your OWN GreetingService @Bean or
 *                              @Component, Spring Boot backs off automatically.
 */
@Configuration
@EnableConfigurationProperties(GreetingProperties.class) // activates property binding
@ConditionalOnProperty(
    prefix = "greeting",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true   // treat "not set" the same as "true" → feature is ON by default
)
public class GreetingAutoConfiguration {

    /**
     * Register the default GreetingService bean.
     *
     * @ConditionalOnMissingBean — the core of auto-configuration's "back-off" behaviour.
     * Spring Boot checks: "Is there already a bean of type GreetingService?"
     *   • NO  → this method runs → DefaultGreetingService is created with the
     *           message from application.properties (greeting.message)
     *   • YES → this method is SKIPPED → your custom bean is used instead
     *
     * Try it: uncomment CustomGreetingService below and notice this bean is skipped.
     */
    @Bean
    @ConditionalOnMissingBean(GreetingService.class)
    public GreetingService greetingService(GreetingProperties props) {
        // props is auto-injected because @EnableConfigurationProperties registered it
        return new DefaultGreetingService(props.getMessage());
    }

    // =========================================================================
    // EXPERIMENT: Override auto-configuration by providing your own bean.
    //
    // Uncomment the method below. Re-run the app and hit /greet?name=World.
    // The response will change to "[YOUR CUSTOM BEAN]..." because
    // @ConditionalOnMissingBean above sees this bean and backs off.
    // =========================================================================
    //
    // @Bean
    // public GreetingService myCustomGreetingService() {
    //     return name -> "[YOUR CUSTOM BEAN] Hey there, " + name + "!";
    // }
}
