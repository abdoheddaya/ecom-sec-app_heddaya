package io.github.abdoheddaya.orderservice.security;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class FeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {

        System.out.println("===== FEIGN INTERCEPTOR =====");

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwt) {

            template.header("Authorization",
                    "Bearer " + jwt.getToken().getTokenValue());

            System.out.println("JWT TOKEN ADDED SUCCESSFULLY");

        } else {
            System.out.println("NO JWT TOKEN FOUND");
        }
    }
}