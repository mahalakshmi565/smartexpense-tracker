package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final UserService userService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final BudgetService budgetService;
    private final SavingsService savingsService;
    private final NotificationService notificationService;
    private final AiInsightService aiInsightService;
    private final UserActivityService userActivityService;

    public DashboardController(UserService userService, ExpenseService expenseService,
                               IncomeService incomeService, BudgetService budgetService,
                               SavingsService savingsService, NotificationService notificationService,
                               AiInsightService aiInsightService, UserActivityService userActivityService) {
        this.userService = userService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
        this.budgetService = budgetService;
        this.savingsService = savingsService;
        this.notificationService = notificationService;
        this.aiInsightService = aiInsightService;
        this.userActivityService = userActivityService;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        userService.updateLastLogin(userDetails.getUsername());

        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        double totalExpense = expenseService.getMonthlyTotal(user.getId(), month, year);
        double totalIncome = incomeService.getMonthlyTotal(user.getId(), month, year);
        double totalSavings = savingsService.getTotalSavings(user.getId());
        long unreadNotifications = notificationService.getUnreadCount(user.getId());

        List<Budget> budgets = budgetService.getByUserAndMonth(user.getId(), month, year);
        List<AiInsight> recentInsights = aiInsightService.getByUser(user.getId()).stream().limit(3).toList();
        List<Expense> recentExpenses = expenseService.getByUser(user.getId()).stream().limit(5).toList();
        List<Object[]> categoryData = expenseService.getCategoryWiseSummary(user.getId(), month, year);

        // Only generate AI insights if none exist (don't block every page load)
        if (recentInsights.isEmpty()) {
            aiInsightService.generateInsights(user);
        }

        // Always recalculate savings so it stays in sync with latest expenses/income
        if (totalIncome > 0) {
            savingsService.calculateAndSave(user, totalIncome, totalExpense, month, year);
        }

        // Refresh insights after potential generation
        List<AiInsight> freshInsights = recentInsights.isEmpty()
                ? aiInsightService.getByUser(user.getId()).stream().limit(3).toList()
                : recentInsights;

        // Log activity (async-safe, quick operation)
        userActivityService.log(user, "Visited Dashboard", UserActivity.ActivityModule.AUTH);

        model.addAttribute("user", user);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalSavings", totalSavings);
        model.addAttribute("netBalance", totalIncome - totalExpense);
        model.addAttribute("unreadNotifications", unreadNotifications);
        model.addAttribute("budgets", budgets);
        model.addAttribute("recentInsights", freshInsights);
        model.addAttribute("recentExpenses", recentExpenses);
        model.addAttribute("categoryData", categoryData);
        model.addAttribute("currentMonth", now.getMonth().name());
        model.addAttribute("currentYear", year);

        return "user/dashboard";
    }
}
