package de.thoelke.projektmanager.service;

import de.thoelke.projektmanager.dto.Dtos.UserRequest;
import de.thoelke.projektmanager.dto.Dtos.UserResponse;
import de.thoelke.projektmanager.model.AppUser;
import de.thoelke.projektmanager.model.Role;
import de.thoelke.projektmanager.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** Der aktuell angemeldete Benutzer. */
    public AppUser current() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    public static UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getRole());
    }

    /** Alle Benutzer des eigenen Mandanten. */
    public List<UserResponse> list() {
        return users.findByMandantId(current().getMandant().getId()).stream()
                .map(UserService::toResponse).toList();
    }

    public UserResponse create(UserRequest req) {
        if (users.findByUsername(req.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Benutzername bereits vergeben");
        }
        AppUser user = new AppUser(req.username(), passwordEncoder.encode(req.password()),
                req.role(), current().getMandant());
        return toResponse(users.save(user));
    }

    public UserResponse changeRole(Long id, Role role) {
        AppUser user = users.findById(id)
                .filter(u -> u.getMandant().getId().equals(current().getMandant().getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.setRole(role);
        return toResponse(user);
    }
}
