package com.blog.common.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

// Injected by JwtAuthFilter into SecurityContext.
// MIGRATION NOTE: Each microservice keeps this class — populated from JWT claims passed by API Gateway.
@Getter
@AllArgsConstructor
public class UserPrincipal {
    private Long id;
    private String username;
}
