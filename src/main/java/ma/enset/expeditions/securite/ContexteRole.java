package ma.enset.expeditions.securite;

import java.util.Objects;

public final class ContexteRole {
    private static final ThreadLocal<Role> COURANT = new ThreadLocal<>();

    private ContexteRole() {}

    public static boolean aRole(Role role) {
        return Objects.requireNonNull(role) == COURANT.get();
    }

    public static void executerAvec(Role role, Runnable action) {
        Role precedent = COURANT.get();
        COURANT.set(Objects.requireNonNull(role));
        try {
            action.run();
        } finally {
            if (precedent == null) {
                COURANT.remove();
            } else {
                COURANT.set(precedent);
            }
        }
    }
}
