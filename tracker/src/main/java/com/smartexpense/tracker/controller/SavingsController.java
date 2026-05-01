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
@RequestMapping("/savings")
public class SavingsController {

    private final SavingsService savingsService;
    private final UserService userService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    public SavingsController(SavingsService savingsService, UserService userService,
                             ExpenseService expenseService, IncomeService incomeService) {
        this.savingsService = savingsService;
        this.userService = userService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());

        // Always recalculate current month's savings for up-to-date figures
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();
        double totalIncome  = incomeService.getMonthlyTotal(user.getId(), month, year);
        double totalExpense = expenseService.getMonthlyTotal(user.getId(), month, year);
        if (totalIncome > 0) {
            savingsService.calculateAndSave(user, totalIncome, totalExpense, month, year);
        }

        List<Savings> savingsList = savingsService.getByUser(user.getId());
        double totalSavings = savingsService.getTotalSavings(user.getId());
        int totalPoints = savingsList.stream()
                .mapToInt(s -> s.getRewardPoints() != null ? s.getRewardPoints() : 0).sum();

        model.addAttribute("savingsList", savingsList);
        model.addAttribute("totalSavings", totalSavings);
        model.addAttribute("totalPoints", totalPoints);
        model.addAttribute("user", user);
        return "user/savings";
    }
}
