package com.ecommerce.shopping.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.shopping.model.User;
import com.ecommerce.shopping.service.UserService;

@Controller
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("content", "login");
        return "layout";
    }
    
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("content", "register");
        return "layout";
    }
    
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {
        
        try {
            // Check if email already exists
            if (userService.emailExists(email)) {
                model.addAttribute("error", "Email already registered!");
                model.addAttribute("content", "register");
                return "layout";
            }
            
            // Create new user
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(password);
            user.setRole("USER");
            
            // Save user
            userService.registerUser(user);
            
            return "redirect:/login?success";
            
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            model.addAttribute("content", "register");
            return "layout";
        }
    }
    
    @GetMapping("/profile")
    public String profile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        userService.getUserByEmail(email).ifPresent(user -> {
            model.addAttribute("user", user);
        });
        
        model.addAttribute("content", "profile");
        return "layout";
    }
}