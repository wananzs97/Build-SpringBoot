package com.yao.common.filter;

import com.yao.common.config.JwtProperties;
import com.yao.common.exception.BusinessException;
import com.yao.common.handler.JwtAuthenticationEntryPoint;
import com.yao.common.result.ResultCode;
import com.yao.common.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private JwtAuthenticationService jwtAuthenticationService;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    private final String JWT_NAME ="Authorization";
    private final String JWT_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //获取请求头，查看是否包含token
        String tokenHeard = request.getHeader(JWT_NAME);
        if (tokenHeard == null || !tokenHeard.startsWith(JWT_PREFIX)) {
            filterChain.doFilter(request,response);
            return;
        }
        String token = tokenHeard.substring(JWT_PREFIX.length()).trim();
        Authentication authentication = null;
        try {
            authentication = jwtAuthenticationService.getAuthentication(token);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();

            jwtAuthenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException("Token无效或已过期", e)
            );
            return;
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request,response);
    }

}
