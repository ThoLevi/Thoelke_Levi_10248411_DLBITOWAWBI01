package de.thoelke.projektmanager.config;

import de.thoelke.projektmanager.model.AppUser;
import de.thoelke.projektmanager.model.Mandant;
import de.thoelke.projektmanager.model.Role;
import de.thoelke.projektmanager.repository.MandantRepository;
import de.thoelke.projektmanager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Legt beim ersten Start einen Demo-Mandanten und Demo-Benutzer an (Passwort = Benutzername). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final MandantRepository mandanten;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(MandantRepository mandanten, UserRepository users, PasswordEncoder passwordEncoder) {
        this.mandanten = mandanten;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        Mandant mandant = mandanten.save(new Mandant("Demo IT-Services GmbH"));
        create("admin", Role.ADMIN, mandant);
        create("leiter", Role.PROJEKTLEITER, mandant);
        create("anna", Role.MITARBEITER, mandant);
        create("ben", Role.MITARBEITER, mandant);
    }

    private void create(String username, Role role, Mandant mandant) {
        users.save(new AppUser(username, passwordEncoder.encode(username), role, mandant));
    }
}
