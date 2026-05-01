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
@RequestMapping("/ai-insights")
public class AiInsightController {

    private final AiInsightService aiInsightService;
    private final UserService userService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    public AiInsightController(AiInsightService aiInsightService,
                               UserService userService,
                               ExpenseService expenseService,
                               IncomeService incomeService) {
        this.aiInsightService = aiInsightService;
        this.userService = userService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());

        // Fetch insights — generate fresh ones if none exist
        List<AiInsight> insights = aiInsightService.getByUser(user.getId());
        if (insights.isEmpty()) {
            aiInsightService.generateInsights(user);
            insights = aiInsightService.getByUser(user.getId());
        }

        // Pass summary stats so the page can show real financial context
        LocalDate now = LocalDate.now();
        double totalIncome  = incomeService.getMonthlyTotal(user.getId(), now.getMonthValue(), now.getYear());
        double totalExpense = expenseService.getMonthlyTotal(user.getId(), now.getMonthValue(), now.getYear());
        double netBalance   = totalIncome - totalExpense;
        double savingsRate  = totalIncome > 0 ? ((totalIncome - totalExpense) / totalIncome) * 100 : 0;

        model.addAttribute("insights", insights);
        model.addAttribute("user", user);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("netBalance", netBalance);
        model.addAttribute("savingsRate", savingsRate);
        model.addAttribute("currentMonth", now.getMonth().name());
        model.addAttribute("currentYear", now.getYear());
        return "user/ai-insights";
    }

    @PostMapping("/generate")
    public String generate(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        aiInsightService.generateInsights(user);
        return "redirect:/ai-insights";
    }
}
