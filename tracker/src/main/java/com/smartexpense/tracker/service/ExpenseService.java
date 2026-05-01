package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final NotificationRepository notificationRepository;
    private final SavingsRepository savingsRepository;
    private final IncomeRepository incomeRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                          BudgetRepository budgetRepository,
                          NotificationRepository notificationRepository,
                          SavingsRepository savingsRepository,
                          IncomeRepository incomeRepository) {
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.notificationRepository = notificationRepository;
        this.savingsRepository = savingsRepository;
        this.incomeRepository = incomeRepository;
    }

    public List<Expense> getByUser(Long userId) {
        return expenseRepository.findByUserIdOrderByDateDesc(userId);
    }

    public List<Expense> getByUserAndDateRange(Long userId, LocalDate start, LocalDate end) {
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, start, end);
    }

    @Transactional
    public Expense save(Expense expense) {

        // ✅ BLOCK CHECK
        if (expense.getUser() != null && expense.getUser().isBlocked()) {
            throw new RuntimeException("Your account is blocked. Cannot add expense.");
        }

        Expense saved = expenseRepository.save(expense);
        updateBudgetUsage(saved);
        refreshSavings(saved.getUser().getId(), saved.getDate());
        return saved;
    }

    @Transactional
    public Expense update(Expense expense) {

        // ✅ BLOCK CHECK
        if (expense.getUser() != null && expense.getUser().isBlocked()) {
            throw new RuntimeException("Your account is blocked. Cannot update expense.");
        }

        Expense updated = expenseRepository.save(expense);
        updateBudgetUsage(updated);
        refreshSavings(updated.getUser().getId(), updated.getDate());
        return updated;
    }

    @Transactional
    public void delete(Long id) {

        Expense expense = expenseRepository.findById(id).orElse(null);

        // ✅ BLOCK CHECK
        if (expense != null && expense.getUser() != null && expense.getUser().isBlocked()) {
            throw new RuntimeException("Your account is blocked. Cannot delete expense.");
        }

        Long userId = (expense != null) ? expense.getUser().getId() : null;
        LocalDate date = (expense != null) ? expense.getDate() : null;

        expenseRepository.deleteById(id);

        if (userId != null && date != null) {
            refreshSavings(userId, date);
        }
    }

    public Expense findById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    public Double getMonthlyTotal(Long userId, int month, int year) {
        Double total = expenseRepository.sumByUserAndMonthYear(userId, month, year);
        return total != null ? total : 0.0;
    }

    public List<Object[]> getCategoryWiseSummary(Long userId, int month, int year) {
        return expenseRepository.findCategoryWiseSumByUserAndMonth(userId, month, year);
    }

    public List<Object[]> getMonthlyTrend(Long userId, int year) {
        return expenseRepository.findMonthlyExpenseTrend(userId, year);
    }

    public Double getAverageExpense(Long userId) {
        Double avg = expenseRepository.findAverageExpenseByUser(userId);
        return avg != null ? avg : 0.0;
    }

    private void refreshSavings(Long userId, LocalDate date) {
        if (userId == null || date == null) return;
        int month = date.getMonthValue();
        int year  = date.getYear();

        Double incomeTotal = incomeRepository.sumByUserAndMonthYear(userId, month, year);
        if (incomeTotal == null || incomeTotal <= 0) return;

        Double expenseTotal = expenseRepository.sumByUserAndMonthYear(userId, month, year);
        if (expenseTotal == null) expenseTotal = 0.0;

        double savedAmount = incomeTotal - expenseTotal;

        Savings savings = savingsRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .orElseGet(() -> {
                    User userRef = new User();
                    userRef.setId(userId);
                    return Savings.builder().user(userRef).month(month).year(year).build();
                });

        savings.setTotalIncome(incomeTotal);
        savings.setTotalExpense(expenseTotal);
        savings.setSavedAmount(Math.max(savedAmount, 0));

        int points = 0;
        Savings.AchievementLevel level = Savings.AchievementLevel.BRONZE;
        if (savedAmount > 0) {
            double rate = (savedAmount / incomeTotal) * 100;
            if (rate >= 30)      { points = 100; level = Savings.AchievementLevel.GOLD; }
            else if (rate >= 15) { points = 50;  level = Savings.AchievementLevel.SILVER; }
            else                 { points = 20;  level = Savings.AchievementLevel.BRONZE; }
        }
        savings.setRewardPoints(points);
        savings.setAchievementLevel(level);
        savingsRepository.save(savings);
    }

    private void updateBudgetUsage(Expense expense) {
        if (expense.getCategory() == null) return;
        int month = expense.getDate().getMonthValue();
        int year  = expense.getDate().getYear();

        budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                expense.getUser().getId(), expense.getCategory().getId(), month, year
        ).ifPresent(budget -> {
            Double used = expenseRepository.sumByUserCategoryAndMonth(
                    expense.getUser().getId(), expense.getCategory().getId(), month, year);
            if (used == null) used = 0.0;
            budget.setUsedAmount(used);
            budget.setRemainingAmount(budget.getTotalBudget() - used);
            budgetRepository.save(budget);

            double percentage = (used / budget.getTotalBudget()) * 100;
            if (percentage >= 80 && !budget.getAlertSent()) {
                Notification notification = Notification.builder()
                        .user(expense.getUser())
                        .message(String.format("ALERT: You have used %.0f%% of your %s budget this month!",
                                percentage, expense.getCategory().getName()))
                        .type(Notification.NotificationType.BUDGET_ALERT)
                        .build();
                notificationRepository.save(notification);
                budget.setAlertSent(true);
                budgetRepository.save(budget);
            }
        });
    }
}