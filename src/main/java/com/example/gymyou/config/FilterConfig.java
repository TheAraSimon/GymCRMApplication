package com.example.gymyou.config;

import com.example.gymyou.logging.AuthenticationFilter;
import com.example.gymyou.logging.RestLoggingFilter;
import com.example.gymyou.logging.TransactionIdFilter;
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
    public FilterRegistrationBean<AuthenticationFilter> authenticationFilterRegistration(
            AuthenticationFilter filter
    ) {
        FilterRegistrationBean<AuthenticationFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Bean
    @Order(3)
    public FilterRegistrationBean<RestLoggingFilter> restLoggingFilterRegistration(
            RestLoggingFilter filter
    ) {
        FilterRegistrationBean<RestLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        return registration;
    }

}
