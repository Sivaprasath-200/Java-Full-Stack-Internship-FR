package com.hr.controller;

import com.hr.dto.RegisterDto;
import com.hr.model.User;
import com.hr.repository.UserRepository;
import com.hr.util.Role;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDto", new RegisterDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerDto") RegisterDto dto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            result.rejectValue("email", "error.email", "An account with this email already exists");
        }
        if (result.hasErrors()) {
            return "register";
        }

        User user = new User(
                dto.getEmail(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getName(),
                Role.EMPLOYEE,
                dto.getPhone()
        );
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please sign in.");
        return "redirect:/login";
    }
}
