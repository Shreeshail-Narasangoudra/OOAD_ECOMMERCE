package com.ecommerce.controller;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String registerPage(Authentication authentication) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String password,
                               RedirectAttributes ra) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        String normalizedName = name == null ? "" : name.trim();

        if (normalizedName.isEmpty() || normalizedEmail.isEmpty() || password == null || password.length() < 6) {
            ra.addFlashAttribute("errorMsg", "Please enter a valid name, email, and a password with at least 6 characters.");
            return "redirect:/register";
        }

        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            ra.addFlashAttribute("errorMsg", "An account with this email already exists.");
            return "redirect:/register";
        }

        User user = User.builder()
                .name(normalizedName)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .role(User.Role.CUSTOMER)
                .build();

        userRepository.save(user);
        ra.addFlashAttribute("successMsg", "Registration successful. Please sign in.");
        return "redirect:/login";
    }
}
