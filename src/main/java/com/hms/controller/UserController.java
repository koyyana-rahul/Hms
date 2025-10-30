package com.hms.controller;

import com.hms.entity.Role;
import com.hms.entity.User;
import com.hms.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.regex.Pattern;

@Controller
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("submitted", false);
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam String confirmPassword,
            @RequestParam String role,
            Model model,
            HttpServletRequest request) {
        boolean hasErrors = false;
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getAllErrors().get(0).getDefaultMessage());
            hasErrors = true;
        } else if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            hasErrors = true;
        } else if (userService.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists");
            hasErrors = true;
        } else if (userService.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already registered");
            hasErrors = true;
        } else if (userService.phoneExists(user.getPhone())) {
            model.addAttribute("error", "Phone number already registered");
            hasErrors = true;
        } else {
            Role userRole;
            try {
                String roleName = role.replaceFirst("ROLE_", "");
                userRole = Role.valueOf(roleName);
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid role selected");
                hasErrors = true;
                userRole = null;
            }
            if (!hasErrors) {
                user.setRole(userRole);
                userService.registerUser(user.getUsername(), user.getEmail(), user.getPassword(), userRole, user.getPhone());
                try {
                    userService.authenticate(user.getUsername(), user.getPassword());
                    return "redirect:/dashboard";
                } catch (Exception e) {
                    e.printStackTrace(); // Log the exception for debugging
                    model.addAttribute("error", "Registration succeeded but automatic login failed. Please log in manually.");
                    model.addAttribute("submitted", true);
                    return "register";
                }
            }
        }
        model.addAttribute("user", user); // preserve entered data
        model.addAttribute("confirmPassword", confirmPassword);
        model.addAttribute("role", role);
        model.addAttribute("submitted", true);
        return "register";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password-form";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, Model model) {
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "No account found with that email.");
            return "forgot-password-form";
        }
        String otp = userService.generateResetToken();
        userService.updateResetToken(email, otp);
        userService.sendMail(email, "Password Reset OTP", "Your OTP for password reset is: " + otp);
        model.addAttribute("email", email);
        return "reset-password-form";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        return "reset-password-form";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String email,
            @RequestParam String otp,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Model model) {
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty() || !otp.equals(userOpt.get().getResetToken())) {
            model.addAttribute("error", "Invalid OTP or email.");
            return "reset-password-form";
        }
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "reset-password-form";
        }
        userService.updatePassword(userOpt.get(), newPassword);
        return "redirect:/login?reset";
    }

    @GetMapping("/check-auth")
    @ResponseBody
    public String checkAuth(Authentication auth) {
        return auth != null ? "Current roles: " + auth.getAuthorities() : "Not authenticated";
    }
}