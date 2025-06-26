package com.example.autos.controller;

import com.example.autos.model.User;
import com.example.autos.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller; // ← Wichtig!
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/save")
    public String saveUser(@Valid @ModelAttribute("user") User user, BindingResult result, Model model) {
        if (result.hasErrors()) {
            log.warn("Benutzerformular enthält Fehler: {}", result.getAllErrors());
            model.addAttribute("user", user);
            return "users/edit";
        }
        try {
            if (user.getId() != null) {
                User existingUser = userRepo.findById(user.getId()).orElse(null);
                if (existingUser != null) {
                    if (user.getPassword() != null && !user.getPassword().isBlank()) {
                        user.setPassword(passwordEncoder.encode(user.getPassword()));
                        log.info("Passwort für Benutzer-ID {} wurde geändert.", user.getId());
                    } else {
                        user.setPassword(existingUser.getPassword());
                        log.info("Passwort für Benutzer-ID {} beibehalten.", user.getId());
                    }
                } else {
                    log.warn("Benutzer mit ID {} nicht gefunden – wird als neu gespeichert.", user.getId());
                    user.setPassword(passwordEncoder.encode(user.getPassword()));
                }
            } else {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
                log.info("Neuer Benutzer wird gespeichert: {}", user.getUsername());
            }

            userRepo.save(user);
            log.info("Benutzer erfolgreich gespeichert: {}", user.getUsername());

        } catch (Exception e) {
            log.error("Fehler beim Speichern des Benutzers: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Beim Speichern ist ein Fehler aufgetreten.");
            return "users/edit";
        }
        return "redirect:/users";
    }
}
