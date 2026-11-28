package com.ps043.irrigation.config;

import feign.RequestInterceptor;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {

        return requestTemplate -> {

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes)
                            RequestContextHolder
                                    .getRequestAttributes();

            if (attributes != null) {

                HttpServletRequest request =
                        attributes.getRequest();

                String username =
                        request.getHeader("X-Auth-Username");

                String role =
                        request.getHeader("X-Auth-Role");

                if (username != null) {

                    requestTemplate.header(
                            "X-Auth-Username",
                            username
                    );
                }

                if (role != null) {

                    requestTemplate.header(
                            "X-Auth-Role",
                            role
                    );
                }
            }
        };
    }
}