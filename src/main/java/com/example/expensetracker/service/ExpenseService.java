package com.example.expensetracker.service;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.repository.ExpenseRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Expense not found with id: " + id));
    }

    public Expense saveExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    public Expense updateExpense(Long id, Expense updatedExpense) {
        Expense expense = getExpenseById(id);

        expense.setTitle(updatedExpense.getTitle());
        expense.setAmount(updatedExpense.getAmount());
        expense.setCategory(updatedExpense.getCategory());
        expense.setDate(updatedExpense.getDate());

        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }

    public List<Expense> searchByTitle(String title) {
        return expenseRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Expense> filterByCategory(String category) {
        return expenseRepository.findByCategoryIgnoreCase(category);
    }

    // Get all unique categories dynamically
    public List<String> getAllCategories() {
        return expenseRepository.findAll()
                .stream()
                .map(Expense::getCategory)
                .filter(category -> category != null && !category.trim().isEmpty())
                .map(String::trim)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public double getTotalExpenses() {
        return expenseRepository.findAll()
                .stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<String, Double> getCategoryWiseSpending() {
        return expenseRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public Map<String, Double> getMonthlySpending() {
        return expenseRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getDate().getMonth().toString(),
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public Map<Integer, Double> getYearlySpending() {
        return expenseRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getDate().getYear(),
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public List<Expense> filterByDate(
            LocalDate startDate,
            LocalDate endDate) {

        return expenseRepository.findByDateBetween(startDate, endDate);
    }
}