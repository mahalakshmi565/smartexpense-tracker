package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AiInsightService {

    private final AiInsightRepository aiInsightRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final IncomeRepository incomeRepository;
    private final NotificationRepository notificationRepository;

    public AiInsightService(AiInsightRepository aiInsightRepository,
                            ExpenseRepository expenseRepository,
                            BudgetRepository budgetRepository,
                            IncomeRepository incomeRepository,
                            NotificationRepository notificationRepository) {
        this.aiInsightRepository = aiInsightRepository;
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.incomeRepository = incomeRepository;
        this.notificationRepository = notificationRepository;
    }

    public List<AiInsight> getByUser(Long userId) {
        return aiInsightRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void generateInsights(User user) {
        aiInsightRepository.deleteByUserId(user.getId());

        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        detectSpendingPatterns(user, month, year);
        detectAnomalies(user);
        predictBudgetBreach(user, month, year);
        identifyTopSpendingCategory(user, month, year);
        generateRecommendations(user, month, year);
        analyzeIncomeStability(user, month, year);
    }

    private void detectSpendingPatterns(User user, int month, int year) {
        Double monthlyTotal = expenseRepository.sumByUserAndMonthYear(user.getId(), month, year);
        if (monthlyTotal == null) monthlyTotal = 0.0;

        Double avgExpense = expenseRepository.findAverageExpenseByUser(user.getId());
        if (avgExpense == null) avgExpense = 0.0;

        String message;
        double confidence;

        if (monthlyTotal > avgExpense * 1.3) {
            message = "Spending Pattern: Your spending this month (Rs." + String.format("%.0f", monthlyTotal) +
                    ") is 30% higher than your average (Rs." + String.format("%.0f", avgExpense) +
                    "). Consider reviewing your expenses.";
            confidence = 85.0;
        } else if (monthlyTotal < avgExpense * 0.7) {
            message = "Spending Pattern: Your spending this month (Rs." + String.format("%.0f", monthlyTotal) +
                    ") is 30% lower than your average. Keep it up!";
            confidence = 90.0;
        } else {
            message = "Spending Pattern: Your spending this month is within normal range at Rs." +
                    String.format("%.0f", monthlyTotal) + ".";
            confidence = 75.0;
        }

        saveInsight(user, AiInsight.InsightType.SPENDING_PATTERN, message, confidence);
    }

    private void detectAnomalies(User user) {
        Double avg = expenseRepository.findAverageExpenseByUser(user.getId());
        if (avg == null || avg == 0) return;

        List<Expense> recentExpenses = expenseRepository.findByUserIdOrderByDateDesc(user.getId());
        recentExpenses.stream().limit(20).forEach(expense -> {
            if (expense.getAmount() > avg * 2.5) {
                String msg = "Anomaly Detected: An unusual expense of Rs." +
                        String.format("%.0f", expense.getAmount()) +
                        " was recorded for '" + expense.getDescription() + "' on " + expense.getDate() +
                        ". This is significantly higher than your average of Rs." +
                        String.format("%.0f", avg) + ".";
                saveInsight(user, AiInsight.InsightType.ANOMALY, msg, 88.0);

                Notification notif = Notification.builder()
                        .user(user)
                        .message("Unusual high expense of Rs." + String.format("%.0f", expense.getAmount()) + " detected!")
                        .type(Notification.NotificationType.AI_SUGGESTION)
                        .build();
                notificationRepository.save(notif);
            }
        });
    }

    private void predictBudgetBreach(User user, int month, int year) {
        List<Budget> budgets = budgetRepository.findByUserIdAndMonthAndYear(user.getId(), month, year);
        LocalDate now = LocalDate.now();
        int dayOfMonth = now.getDayOfMonth();
        int daysInMonth = now.lengthOfMonth();

        for (Budget budget : budgets) {
            if (budget.getTotalBudget() == 0) continue;
            double usageRate = budget.getUsedAmount() / budget.getTotalBudget();
            double timeRate = (double) dayOfMonth / daysInMonth;

            String categoryName = budget.getCategory() != null ? budget.getCategory().getName() : "Overall";

            if (usageRate > timeRate * 1.2) {
                double predictedEnd = budget.getUsedAmount() / timeRate;
                String msg = "Budget Prediction: At current spending rate, you will likely exceed your " +
                        categoryName + " budget by Rs." +
                        String.format("%.0f", (predictedEnd - budget.getTotalBudget())) + " this month.";
                saveInsight(user, AiInsight.InsightType.PREDICTION, msg, 80.0);
            }
        }
    }

    private void identifyTopSpendingCategory(User user, int month, int year) {
        List<Object[]> categoryData = expenseRepository.findCategoryWiseSumByUserAndMonth(user.getId(), month, year);
        if (!categoryData.isEmpty()) {
            Object[] top = categoryData.get(0);
            String catName = (String) top[0];
            Double amount = (Double) top[1];
            String msg = "Top Spending Category: '" + catName + "' accounts for Rs." +
                    String.format("%.0f", amount) +
                    " this month - your highest spending area. Consider setting a budget for this category.";
            saveInsight(user, AiInsight.InsightType.SPENDING_PATTERN, msg, 95.0);
        }
    }

    private void generateRecommendations(User user, int month, int year) {
        Double totalExpense = expenseRepository.sumByUserAndMonthYear(user.getId(), month, year);
        Double totalIncome = incomeRepository.sumByUserAndMonthYear(user.getId(), month, year);

        if (totalExpense == null) totalExpense = 0.0;
        if (totalIncome == null || totalIncome == 0) return;

        double savingsRate = ((totalIncome - totalExpense) / totalIncome) * 100;

        String msg;
        if (savingsRate < 0) {
            msg = "Recommendation: You are spending more than you earn this month! " +
                    "Immediate action needed. Try to cut non-essential expenses.";
        } else if (savingsRate < 10) {
            msg = "Recommendation: Your savings rate is only " + String.format("%.1f", savingsRate) +
                    "%. Aim for at least 20% of your income for financial stability.";
        } else if (savingsRate < 20) {
            msg = "Recommendation: Good job! Your savings rate is " + String.format("%.1f", savingsRate) +
                    "%. Try to push it up to 20% for better financial health.";
        } else {
            msg = "Recommendation: Excellent! Your savings rate of " + String.format("%.1f", savingsRate) +
                    "% is great. Consider investing your surplus for long-term growth.";
        }
        saveInsight(user, AiInsight.InsightType.RECOMMENDATION, msg, 92.0);

        Notification notif = Notification.builder()
                .user(user)
                .message(msg)
                .type(Notification.NotificationType.AI_SUGGESTION)
                .build();
        notificationRepository.save(notif);
    }

    private void analyzeIncomeStability(User user, int month, int year) {
        Double thisMonthIncome = incomeRepository.sumByUserAndMonthYear(user.getId(), month, year);
        int prevMonth = month == 1 ? 12 : month - 1;
        int prevYear = month == 1 ? year - 1 : year;
        Double prevMonthIncome = incomeRepository.sumByUserAndMonthYear(user.getId(), prevMonth, prevYear);

        if (thisMonthIncome == null || prevMonthIncome == null || prevMonthIncome == 0) return;

        double changePercent = ((thisMonthIncome - prevMonthIncome) / prevMonthIncome) * 100;

        String msg;
        if (Math.abs(changePercent) > 20) {
            msg = "Income Stability: Your income changed by " + String.format("%.1f", changePercent) +
                    "% compared to last month. " +
                    (changePercent < 0 ? "Income instability detected - review your expenses." :
                            "Great income growth this month!");
        } else {
            msg = "Income Stability: Your income is stable this month at Rs." +
                    String.format("%.0f", thisMonthIncome) + ".";
        }
        saveInsight(user, AiInsight.InsightType.SPENDING_PATTERN, msg, 85.0);
    }

    private void saveInsight(User user, AiInsight.InsightType type, String message, double confidence) {
        AiInsight insight = AiInsight.builder()
                .user(user)
                .insightType(type)
                .message(message)
                .confidenceScore(confidence)
                .build();
        aiInsightRepository.save(insight);
    }

    @Transactional
    public void markRead(Long id) {
        aiInsightRepository.findById(id).ifPresent(i -> {
            i.setIsRead(true);
            aiInsightRepository.save(i);
        });
    }
}
