package com.yao.common.filter;

import org.springframework.security.core.Authentication;

public interface JwtAuthenticationService {
    Authentication getAuthentication(String token);
}
