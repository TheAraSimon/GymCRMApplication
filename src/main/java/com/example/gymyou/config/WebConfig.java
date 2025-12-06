package com.example.gymyou.config;

import com.example.gymyou.logging.UserAccessInterceptor;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.example.gymyou")
public class WebConfig implements WebMvcConfigurer {
    private final UserAccessInterceptor userAccessInterceptor;

    public WebConfig(UserAccessInterceptor userAccessInterceptor) {
        this.userAccessInterceptor = userAccessInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userAccessInterceptor)
                .addPathPatterns("/api/trainees/**", "/api/trainers/**", "/api/trainings/**");
    }
}
