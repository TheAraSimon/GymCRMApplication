package com.example.gymyou.config;

import com.example.gymyou.logging.RestLoggingFilter;
import com.example.gymyou.logging.TransactionIdFilter;
import jakarta.servlet.Filter;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class MainWebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{
                DataSourceConfig.class,
                JpaConfig.class,
                AppConfig.class
        };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{
                WebConfig.class
        };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    protected Filter[] getServletFilters() {
        return new Filter[]{
                new TransactionIdFilter(),
                new DelegatingFilterProxy("authenticationFilter"),
                new RestLoggingFilter()
        };
    }
}
