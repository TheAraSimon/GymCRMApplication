package org.example.trainerworkloadservice.config;

import org.example.trainerworkloadservice.logging.RestLoggingFilter;
import org.example.trainerworkloadservice.logging.TransactionIdFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class FilterConfig {

    @Bean
    @Order(1)
    public FilterRegistrationBean<TransactionIdFilter> transactionIdFilterRegistration(
            TransactionIdFilter filter
    ) {
        FilterRegistrationBean<TransactionIdFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Bean
    @Order(2)
    public FilterRegistrationBean<RestLoggingFilter> restLoggingFilterRegistration(
            RestLoggingFilter filter
    ) {
        FilterRegistrationBean<RestLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        return registration;
    }

}
