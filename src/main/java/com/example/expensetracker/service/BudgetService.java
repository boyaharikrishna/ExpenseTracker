package com.example.expensetracker.service;

import com.example.expensetracker.entity.Budget;
import com.example.expensetracker.repository.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BudgetService {

    @Autowired
    private BudgetRepository budgetRepository;

    public Budget saveBudget(double amount) {

        Optional<Budget> existingBudget =
                budgetRepository.findAll().stream().findFirst();

        if (existingBudget.isPresent()) {
            Budget budget = existingBudget.get();
            budget.setAmount(amount);
            return budgetRepository.save(budget);
        }

        Budget budget = new Budget(amount);
        return budgetRepository.save(budget);
    }

    public double getBudgetAmount() {

        return budgetRepository.findAll()
                .stream()
                .findFirst()
                .map(Budget::getAmount)
                .orElse(0.0);
    }
}