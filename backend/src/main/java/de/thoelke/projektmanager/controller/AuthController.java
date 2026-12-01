package de.thoelke.projektmanager.controller;

import de.thoelke.projektmanager.dto.Dtos.UserResponse;
import de.thoelke.projektmanager.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** Dient dem Frontend als Login-Prüfung: liefert den angemeldeten Benutzer. */
    @GetMapping
    public UserResponse me() {
        return UserService.toResponse(userService.current());
    }
}
