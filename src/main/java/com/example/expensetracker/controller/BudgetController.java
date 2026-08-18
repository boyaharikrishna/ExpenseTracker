package com.example.expensetracker.controller;

import com.example.expensetracker.service.BudgetService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    // Check Login
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("username") != null;
    }

    // Show Budget Page
    @GetMapping("/budget")
    public String showBudget(
            Model model,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute(
                "budgetAmount",
                budgetService.getBudgetAmount()
        );

        return "budget";
    }

    // Save Budget
    @PostMapping("/budget/save")
    public String saveBudget(
            @RequestParam double amount,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        budgetService.saveBudget(amount);

        return "redirect:/dashboard";
    }
}