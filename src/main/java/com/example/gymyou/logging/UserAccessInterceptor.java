package com.example.gymyou.logging;

import com.example.gymyou.exception.AuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

@Component
@Slf4j
public class UserAccessInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {

        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        if (handlerMethod.getMethod().isAnnotationPresent(SkipUserCheck.class)) {
            return true;
        }

        String authenticatedUser = (String) request.getAttribute("authenticatedUser");

        if (authenticatedUser == null) {
            return true;
        }

        String pathUser = extractPathUser(request);

        if (pathUser != null && !pathUser.equals(authenticatedUser)) {
            log.info("txId={} [UserAccessInterceptor] User {} cannot access resource of {}",
                    TransactionContext.getTransactionId(), authenticatedUser, pathUser);
            throw new AuthenticationException("Cannot operate on another user's profile");
        }

        return true;
    }

    private String extractPathUser(HttpServletRequest request) {
        Object attribute = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        if (!(attribute instanceof Map<?, ?> variables)) {
            return null;
        }

        return (String) variables.get("username");
    }
}
