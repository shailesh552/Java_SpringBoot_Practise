package org.example.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Filter Configuration to register JWT filter
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilter(JwtFilter jwtFilter) {
        FilterRegistrationBean<JwtFilter> filterBean = new FilterRegistrationBean<>(jwtFilter);
        filterBean.setOrder(1);
        return filterBean;
    }
}
