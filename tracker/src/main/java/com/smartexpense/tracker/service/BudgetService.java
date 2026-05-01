package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.Budget;
import com.smartexpense.tracker.repository.BudgetRepository;
import com.smartexpense.tracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;

    public BudgetService(BudgetRepository budgetRepository, ExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<Budget> getByUser(Long userId) {
        return budgetRepository.findByUserIdOrderByYearDescMonthDesc(userId);
    }

    public List<Budget> getByUserAndMonth(Long userId, int month, int year) {
        return budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);
    }

    /**
     * Save a new budget and immediately sync usedAmount from already-existing expenses.
     * This fixes the case where expenses were added BEFORE the budget was created.
     */
    @Transactional
    public Budget save(Budget budget) {
        // Sync used amount from existing expenses before persisting
        syncUsedAmount(budget);
        return budgetRepository.save(budget);
    }

    @Transactional
    public Budget update(Budget budget) {
        // Sync used amount from existing expenses on every update too
        syncUsedAmount(budget);
        return budgetRepository.save(budget);
    }

    @Transactional
    public void delete(Long id) {
        budgetRepository.deleteById(id);
    }

    public Budget findById(Long id) {
        return budgetRepository.findById(id).orElseThrow(() -> new RuntimeException("Budget not found"));
    }

    public Optional<Budget> findByUserCategoryAndMonth(Long userId, Long categoryId, int month, int year) {
        return budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(userId, categoryId, month, year);
    }

    public double getUsagePercentage(Budget budget) {
        if (budget.getTotalBudget() == null || budget.getTotalBudget() == 0) return 0;
        double used = budget.getUsedAmount() != null ? budget.getUsedAmount() : 0.0;
        return (used / budget.getTotalBudget()) * 100;
    }

    // ── Internal helper: recalculate usedAmount from DB expenses ─────────────
    private void syncUsedAmount(Budget budget) {
        if (budget.getUser() == null || budget.getMonth() == null || budget.getYear() == null
                || budget.getTotalBudget() == null) {
            budget.setUsedAmount(0.0);
            budget.setRemainingAmount(budget.getTotalBudget() != null ? budget.getTotalBudget() : 0.0);
            return;
        }

        Long userId     = budget.getUser().getId();
        int  month      = budget.getMonth();
        int  year       = budget.getYear();
        Double used;

        if (budget.getCategory() != null && budget.getCategory().getId() != null) {
            // Category-specific budget: sum only expenses in that category
            used = expenseRepository.sumByUserCategoryAndMonth(userId, budget.getCategory().getId(), month, year);
        } else {
            // Overall (no category) budget: sum all expenses in that month
            used = expenseRepository.sumByUserAndMonthYear(userId, month, year);
        }

        if (used == null) used = 0.0;
        budget.setUsedAmount(used);
        budget.setRemainingAmount(budget.getTotalBudget() - used);
    }
}
