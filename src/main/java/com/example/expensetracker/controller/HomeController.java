package com.example.expensetracker.controller;

import com.example.expensetracker.service.BudgetService;
import com.example.expensetracker.service.ExpenseService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private BudgetService budgetService;

    @GetMapping("/")
    public String home(HttpSession session) {

        if (session.getAttribute("username") != null) {
            return "redirect:/dashboard";
        }

        return "redirect:/register";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        // Check user login
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }

        double totalSpending = expenseService.getTotalExpenses();
        double budgetAmount = budgetService.getBudgetAmount();
        double remainingBudget = budgetAmount - totalSpending;

        model.addAttribute("totalExpenses",
                expenseService.getAllExpenses().size());

        model.addAttribute("totalSpending", totalSpending);
        model.addAttribute("budgetAmount", budgetAmount);
        model.addAttribute("remainingBudget", remainingBudget);

        model.addAttribute("overspending",
                budgetAmount > 0 && totalSpending > budgetAmount);

        model.addAttribute("categoryWiseSpending",
                expenseService.getCategoryWiseSpending());

        model.addAttribute("monthlySpending",
                expenseService.getMonthlySpending());

        model.addAttribute("yearlySpending",
                expenseService.getYearlySpending());

        return "index";
    }
}