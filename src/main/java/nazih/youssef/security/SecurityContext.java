package nazih.youssef.security;

import java.util.Set;

public final class SecurityContext {
    private static final SecurityContext INSTANCE = new SecurityContext();

    private final ThreadLocal<Set<String>> currentRoles = new ThreadLocal<>();

    private SecurityContext() {
    }

    public static SecurityContext getInstance() {
        return INSTANCE;
    }

    public void authenticate(String username, String password) {
        clear();
        if (!"1234".equals(password))
            throw new SecurityException("Invalid demo credentials");
        Set<String> roles = switch (username) {
            case "user" -> Set.of("USER");
            case "root" -> Set.of("USER", "ADMIN");
            default -> throw new SecurityException("Invalid demo credentials");
        };
        currentRoles.set(roles);
    }

    public boolean hasRole(String role) {
        Set<String> roles = currentRoles.get();
        return roles != null && roles.contains(role);
    }

    public void clear() {
        currentRoles.remove();
    }
}
