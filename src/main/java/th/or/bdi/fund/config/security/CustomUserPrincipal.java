package th.or.bdi.fund.config.security;

import java.util.Set;

public class CustomUserPrincipal {
    private final Long id;
    private final String username;
    private final Set<String> roles;

    public CustomUserPrincipal(Long id, String username, Set<String> roles) {
        this.id = id;
        this.username = username;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}