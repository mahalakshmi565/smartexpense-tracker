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
@RequestMapping("/budget")
public class BudgetController {

    private final BudgetService budgetService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final UserActivityService userActivityService;

    public BudgetController(BudgetService budgetService, CategoryService categoryService,
                            UserService userService, UserActivityService userActivityService) {
        this.budgetService = budgetService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.userActivityService = userActivityService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        LocalDate now = LocalDate.now();
        List<Budget> budgets = budgetService.getByUser(user.getId());
        List<Category> categories = categoryService.getByUser(user.getId());
        model.addAttribute("budgets", budgets);
        model.addAttribute("categories", categories);
        model.addAttribute("newBudget", new Budget());
        model.addAttribute("user", user);
        model.addAttribute("currentMonth", now.getMonthValue());
        model.addAttribute("currentYear", now.getYear());
        return "user/budget";
    }

    @PostMapping("/add")
    public String add(@AuthenticationPrincipal UserDetails userDetails,
                      @ModelAttribute Budget budget,
                      @RequestParam(required = false) Long categoryId,
                      RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());

        // Feature gating: FREE users limited to 3 budgets (Feature 4)
        if (user.getSubscriptionType() == User.SubscriptionType.FREE) {
            long existingCount = budgetService.getByUser(user.getId()).size();
            if (existingCount >= 3) {
                redirectAttributes.addFlashAttribute("error",
                        "Free plan is limited to 3 budgets. Upgrade to Premium for unlimited budgets!");
                return "redirect:/budget";
            }
        }

        budget.setUser(user);
        if (categoryId != null) budget.setCategory(categoryService.findById(categoryId));
        budgetService.save(budget);
        userActivityService.log(user, "Set budget: Rs." + budget.getTotalBudget(), UserActivity.ActivityModule.BUDGET);
        redirectAttributes.addFlashAttribute("success", "Budget set successfully!");
        return "redirect:/budget";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Budget budget,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        Budget existing = budgetService.findById(id);
        existing.setTotalBudget(budget.getTotalBudget());
        existing.setMonth(budget.getMonth());
        existing.setYear(budget.getYear());
        budgetService.update(existing);
        userActivityService.log(user, "Updated budget ID: " + id, UserActivity.ActivityModule.BUDGET);
        redirectAttributes.addFlashAttribute("success", "Budget updated!");
        return "redirect:/budget";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        budgetService.delete(id);
        userActivityService.log(user, "Deleted budget ID: " + id, UserActivity.ActivityModule.BUDGET);
        redirectAttributes.addFlashAttribute("success", "Budget deleted.");
        return "redirect:/budget";
    }
}

