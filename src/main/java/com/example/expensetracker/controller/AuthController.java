package com.example.expensetracker.controller;

import com.example.expensetracker.entity.User;
import com.example.expensetracker.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute User user,
            Model model) {

        boolean registered = userService.registerUser(user);

        if (!registered) {
            model.addAttribute("error", "Username already exists!");
            return "register";
        }

        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {

        // Already logged in
        if (session.getAttribute("username") != null) {
            return "redirect:/dashboard";
        }

        return "login";
    }

    @PostMapping("/login")
    public String loginUser(
            @RequestParam String username,
            @RequestParam String password,
            Model model,
            HttpSession session) {

        boolean valid = userService.validateUser(username, password);

        if (valid) {
            session.setAttribute("username", username);
            return "redirect:/dashboard";
        }

        model.addAttribute("error", "Invalid username or password!");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}