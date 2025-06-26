package com.example.autos.controller;

import com.example.autos.dto.UserRegistrationDto;
import com.example.autos.model.User;
import com.example.autos.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegistrationController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showRegistrationForm(Model model) {
        model.addAttribute("userDto", new UserRegistrationDto());
        return "users/register";
    }

    @PostMapping
    public String registerUser(
            @Valid @ModelAttribute("userDto") UserRegistrationDto userDto,
            BindingResult result,
            Model model
    ) {
        if (userRepo.findByUsername(userDto.getUsername()).isPresent()) {
            result.rejectValue("username", null, "Username already exists.");
        }

        if (result.hasErrors()) {
            return "users/register";
        }

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRole(userDto.getRole()); // <-- nur "USER" oder "ADMIN"

        userRepo.save(user);
        return "redirect:/login?registered";
    }
}
