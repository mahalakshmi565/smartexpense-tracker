package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/income")
public class IncomeController {

    private final IncomeService incomeService;
    private final UserService userService;
    private final UserActivityService userActivityService;

    public IncomeController(IncomeService incomeService, UserService userService,
                            UserActivityService userActivityService) {
        this.incomeService = incomeService;
        this.userService = userService;
        this.userActivityService = userActivityService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("incomes", incomeService.getByUser(user.getId()));
        model.addAttribute("newIncome", new Income());
        model.addAttribute("user", user);
        return "user/income";
    }

    @PostMapping("/add")
    public String add(@AuthenticationPrincipal UserDetails userDetails,
                      @ModelAttribute Income income,
                      @RequestParam(required = false) String sourceSelect,
                      @RequestParam(required = false) String customSource,
                      RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        income.setUser(user);
        if (income.getDate() == null) income.setDate(LocalDate.now());

        // Resolve and validate source
        String resolvedSource = resolveSource(sourceSelect, customSource);
        if (resolvedSource == null || resolvedSource.isBlank()) {
            redirectAttributes.addFlashAttribute("error",
                    "Please select an income source. If it's not listed, choose 'Other' and type it in.");
            return "redirect:/income";
        }
        income.setSource(resolvedSource);

        // Validate amount
        if (income.getAmount() == null || income.getAmount() <= 0) {
            redirectAttributes.addFlashAttribute("error", "Please enter a valid positive amount.");
            return "redirect:/income";
        }

        incomeService.save(income);
        userActivityService.log(user, "Added income: Rs." + income.getAmount(),
                UserActivity.ActivityModule.INCOME);
        redirectAttributes.addFlashAttribute("success", "Income added successfully!");
        return "redirect:/income";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Income income,
                         @RequestParam(required = false) String sourceSelect,
                         @RequestParam(required = false) String customSource,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        Income existing = incomeService.findById(id);

        // Resolve source - if null/blank, keep the existing source (backward compat)
        String resolvedSource = resolveSource(sourceSelect, customSource);
        existing.setSource(resolvedSource != null && !resolvedSource.isBlank()
                ? resolvedSource : existing.getSource());

        existing.setAmount(income.getAmount());
        existing.setDate(income.getDate() != null ? income.getDate() : existing.getDate());
        existing.setIncomeType(income.getIncomeType());
        existing.setRecurring(income.getRecurring());
        existing.setDescription(income.getDescription());
        incomeService.update(existing);
        userActivityService.log(user, "Updated income ID: " + id,
                UserActivity.ActivityModule.INCOME);
        redirectAttributes.addFlashAttribute("success", "Income updated successfully!");
        return "redirect:/income";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        incomeService.delete(id);
        userActivityService.log(user, "Deleted income ID: " + id, UserActivity.ActivityModule.INCOME);
        redirectAttributes.addFlashAttribute("success", "Income deleted.");
        return "redirect:/income";
    }

    @GetMapping("/api/monthly-trend")
    @ResponseBody
    public List<Object[]> monthlyTrend(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return incomeService.getMonthlyTrend(user.getId(), LocalDate.now().getYear());
    }

    /**
     * Resolves the final income source string.
     * If sourceSelect == "Other" AND customSource is non-blank, use customSource.
     * Otherwise use sourceSelect. Falls back to existing field value if both are null.
     */
    private String resolveSource(String sourceSelect, String customSource) {
        if ("Other".equals(sourceSelect) && customSource != null && !customSource.isBlank()) {
            return customSource.trim();
        }
        if (sourceSelect != null && !sourceSelect.isBlank()) {
            return sourceSelect.trim();
        }
        return null;
    }
}

