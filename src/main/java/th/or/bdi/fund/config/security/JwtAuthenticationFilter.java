package th.or.bdi.fund.config.security;

import java.io.IOException;

import com.auth0.jwt.exceptions.TokenExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import th.or.bdi.fund.exception.base.BaseExceptionResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;

@Component
public class JwtAuthenticationFilter implements jakarta.servlet.Filter {
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest http = (HttpServletRequest) request;

        if ("OPTIONS".equalsIgnoreCase(http.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = http.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                CustomUserPrincipal user = JwtUtils.parse(token);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        user, null, null);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(http));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                log.error("[JwtAuthenticationFilter] Invalid token: {}", e.getMessage(), e);

                if (e instanceof TokenExpiredException) {
                    HttpServletResponse httpResponse = (HttpServletResponse) response;
                    addCorsHeaders(http, httpResponse);
                    httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    httpResponse.setContentType("application/json;charset=UTF-8");

                    BaseExceptionResponse body = BaseExceptionResponse.builder()
                            .errorCode(HttpServletResponse.SC_UNAUTHORIZED)
                            .message("UNAUTHORIZED")
                            .errors(Arrays.asList("Token expired"))
                            .build();
                    new ObjectMapper().writeValue(httpResponse.getWriter(), body);
                    return;
                }
                // Token invalid (not expired) → proceed without auth context
            }
        } else {
            log.info("[JwtAuthenticationFilter] No Bearer token found");
        }
        chain.doFilter(request, response);
    }

    private void addCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        if (origin != null) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Vary", "Origin");
        }
    }
}
