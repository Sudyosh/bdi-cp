package th.or.bdi.fund.config.security;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

@Component
public class JwtUtils {
    private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);
    private static String secret;

    public JwtUtils(@Value("${jwt.secret}") String configuredSecret) {
        log.info("Initializing JwtUtils with configured secret");
        JwtUtils.secret = configuredSecret;
    }

    public static CustomUserPrincipal parse(String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                throw new IllegalArgumentException("Empty token");
            }
            Algorithm algorithm = Algorithm.HMAC256(secret.getBytes(StandardCharsets.UTF_8));
            DecodedJWT jwt = JWT.require(algorithm)
                    .build()
                    .verify(token);

            // New structure: { sub, email, roles }
            String sub = jwt.getSubject(); // sub
            Object emailObj = jwt.getClaim("email").as(Object.class);
            String username = emailObj != null ? emailObj.toString() : null;

            List<String> rolesList = jwt.getClaim("roles").asList(String.class);
            Set<String> roles = rolesList != null ? new HashSet<>(rolesList) : Collections.emptySet();

            Long userId = null;
            if (sub != null && !sub.isBlank()) {
                try {
                    userId = Long.parseLong(sub);
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Invalid subject in token");
                }
            }
            return new CustomUserPrincipal(userId, username, roles);
        } catch (Exception e) {
            log.error("[JwtUtils] Token verification failed: {}", e.getMessage(), e);
            throw e;
        }
    }
}
