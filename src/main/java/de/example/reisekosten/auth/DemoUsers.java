package de.example.reisekosten.auth;

import dev.meak.auth.LocalCredentialRepository;
import dev.meak.auth.LocalCredentialService;
import dev.meak.auth.UserAccountImpl;
import dev.meak.auth.UserAccountService;
import dev.meak.context.AppContextInitializedEvent;
import dev.meak.context.Component;
import dev.meak.context.EventListener;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Fictive local demo accounts. Roles: USER = Mitarbeiter, MANAGER = Vorgesetzte.
 * All demo accounts share the password from the environment variable REISEKOSTEN_DEMO_PASSWORD,
 * which is read only at first start and never written into the source code.
 */
@Component
public class DemoUsers implements UserAccountService<UserAccountImpl> {

    static final Map<String, Set<String>> ACCOUNTS = Map.of(
            "anna", Set.of("USER"),
            "ben", Set.of("USER"),
            "vera", Set.of("MANAGER"));

    private final LocalCredentialRepository records;
    private final LocalCredentialService passwords;

    DemoUsers(LocalCredentialRepository records, LocalCredentialService passwords) {
        this.records = records;
        this.passwords = passwords;
    }

    @EventListener
    public void provision(AppContextInitializedEvent event) {
        for (String id : ACCOUNTS.keySet()) {
            if (records.findByUserId(id).isPresent()) continue;
            String initial = System.getenv("REISEKOSTEN_DEMO_PASSWORD");
            if (initial == null || initial.isBlank()) {
                throw new IllegalStateException("Bitte REISEKOSTEN_DEMO_PASSWORD beim ersten Start setzen.");
            }
            passwords.setPassword(id, initial);
        }
    }

    @Override
    public Optional<UserAccountImpl> getUserAccount(String userId) {
        Set<String> roles = ACCOUNTS.get(userId);
        if (roles == null) return Optional.empty();
        var user = new UserAccountImpl();
        user.setUserId(userId);
        user.setPreferredUsername(userId);
        user.setRoles(roles);
        return Optional.of(user);
    }

    @Override
    public void saveUserAccount(UserAccountImpl userAccount) {
        throw new UnsupportedOperationException("Local login only");
    }
}
