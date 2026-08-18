package com.example.expensetracker.controller;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.service.ExpenseService;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    // Check Login
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("username") != null;
    }

    // View Expenses + Search + Category + Date Filter
    @GetMapping
    public String listExpenses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Model model,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        List<Expense> expenses;

        if (search != null && !search.isEmpty()) {
            expenses = expenseService.searchByTitle(search);

        } else if (category != null && !category.isEmpty()) {
            expenses = expenseService.filterByCategory(category);

        } else if (startDate != null && endDate != null) {
            expenses = expenseService.filterByDate(startDate, endDate);

        } else {
            expenses = expenseService.getAllExpenses();
        }

        model.addAttribute("expenses", expenses);

        // Send all database categories to expenses.html
        model.addAttribute(
                "categories",
                expenseService.getAllCategories()
        );

        return "expenses";
    }

    // Show Add Expense Form
    @GetMapping("/add")
    public String showAddForm(Model model, HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute("expense", new Expense());

        return "add-expense";
    }

    // Save Expense + Custom Category
    @PostMapping("/save")
    public String saveExpense(
            @ModelAttribute Expense expense,
            @RequestParam(required = false) String customCategory,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        if ("Other".equals(expense.getCategory())
                && customCategory != null
                && !customCategory.trim().isEmpty()) {

            expense.setCategory(customCategory.trim());
        }

        expenseService.saveExpense(expense);

        return "redirect:/expenses";
    }

    // Show Edit Expense Form
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute(
                "expense",
                expenseService.getExpenseById(id)
        );

        return "edit-expense";
    }

    // Update Expense
    @PostMapping("/update/{id}")
    public String updateExpense(
            @PathVariable Long id,
            @ModelAttribute Expense expense,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        expenseService.updateExpense(id, expense);

        return "redirect:/expenses";
    }

    // Delete Expense
    @GetMapping("/delete/{id}")
    public String deleteExpense(
            @PathVariable Long id,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        expenseService.deleteExpense(id);

        return "redirect:/expenses";
    }

    // View Expense Details
    @GetMapping("/details/{id}")
    public String viewDetails(
            @PathVariable Long id,
            Model model,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute(
                "expense",
                expenseService.getExpenseById(id)
        );

        return "expense-details";
    }

    // Download CSV
    @GetMapping("/download")
    public void downloadExpenses(
            HttpServletResponse response,
            HttpSession session) throws IOException {

        if (!isLoggedIn(session)) {
            response.sendRedirect("/login");
            return;
        }

        response.setContentType("text/csv");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=expenses.csv"
        );

        PrintWriter writer = response.getWriter();

        writer.println("ID,Title,Amount,Category,Date");

        List<Expense> expenses = expenseService.getAllExpenses();

        for (Expense expense : expenses) {
            writer.println(
                    expense.getId() + "," +
                            expense.getTitle() + "," +
                            expense.getAmount() + "," +
                            expense.getCategory() + "," +
                            expense.getDate()
            );
        }

        writer.flush();
        writer.close();
    }

    // Download Excel
    @GetMapping("/download-excel")
    public void downloadExcel(
            HttpServletResponse response,
            HttpSession session) throws IOException {

        if (!isLoggedIn(session)) {
            response.sendRedirect("/login");
            return;
        }

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=expenses.xlsx"
        );

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Expenses");

        Row headerRow = sheet.createRow(0);

        String[] columns = {
                "ID", "Title", "Amount", "Category", "Date"
        };

        for (int i = 0; i < columns.length; i++) {
            headerRow.createCell(i).setCellValue(columns[i]);
        }

        List<Expense> expenses = expenseService.getAllExpenses();

        int rowNum = 1;

        for (Expense expense : expenses) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(expense.getId());
            row.createCell(1).setCellValue(expense.getTitle());
            row.createCell(2).setCellValue(expense.getAmount());
            row.createCell(3).setCellValue(expense.getCategory());
            row.createCell(4).setCellValue(
                    expense.getDate().toString()
            );
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // Download All Expenses PDF
    @GetMapping("/download-pdf")
    public void downloadPdf(
            HttpServletResponse response,
            HttpSession session) throws Exception {

        if (!isLoggedIn(session)) {
            response.sendRedirect("/login");
            return;
        }

        List<Expense> expenses = expenseService.getAllExpenses();

        createPdf(response, expenses, "All Expenses");
    }

    // Download Selected Category PDF
    @GetMapping("/download-category-pdf")
    public void downloadCategoryPdf(
            @RequestParam String category,
            HttpServletResponse response,
            HttpSession session) throws Exception {

        if (!isLoggedIn(session)) {
            response.sendRedirect("/login");
            return;
        }

        List<Expense> expenses =
                expenseService.filterByCategory(category);

        createPdf(
                response,
                expenses,
                category + " Expenses"
        );
    }

    // Common PDF Creation Method
    private void createPdf(
            HttpServletResponse response,
            List<Expense> expenses,
            String reportTitle) throws Exception {

        response.setContentType("application/pdf");

        String fileName =
                reportTitle.replace(" ", "_") + ".pdf";

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=" + fileName
        );

        Document document = new Document();

        PdfWriter.getInstance(
                document,
                response.getOutputStream()
        );

        document.open();

        document.add(new Paragraph(reportTitle));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(5);

        table.addCell("ID");
        table.addCell("Title");
        table.addCell("Amount");
        table.addCell("Category");
        table.addCell("Date");

        for (Expense expense : expenses) {
            table.addCell(String.valueOf(expense.getId()));
            table.addCell(expense.getTitle());
            table.addCell(String.valueOf(expense.getAmount()));
            table.addCell(expense.getCategory());
            table.addCell(String.valueOf(expense.getDate()));
        }

        document.add(table);
        document.close();
    }
}