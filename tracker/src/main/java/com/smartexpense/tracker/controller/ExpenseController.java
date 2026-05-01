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
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final UserActivityService userActivityService;

    public ExpenseController(ExpenseService expenseService, CategoryService categoryService,
                             UserService userService, UserActivityService userActivityService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.userActivityService = userActivityService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<Expense> expenses = expenseService.getByUser(user.getId());
        List<Category> categories = categoryService.getByUser(user.getId());
        model.addAttribute("expenses", expenses);
        model.addAttribute("categories", categories);
        model.addAttribute("newExpense", new Expense());
        model.addAttribute("user", user);
        return "user/expenses";
    }

    @PostMapping("/add")
    public String add(@AuthenticationPrincipal UserDetails userDetails,
                      @ModelAttribute Expense expense,
                      @RequestParam(required = false) Long categoryId,
                      RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        expense.setUser(user);
        if (categoryId != null) {
            expense.setCategory(categoryService.findById(categoryId));
        }
        if (expense.getDate() == null) expense.setDate(LocalDate.now());
        expenseService.save(expense);
        userActivityService.log(user, "Added expense: Rs." + expense.getAmount(), UserActivity.ActivityModule.EXPENSE);
        redirectAttributes.addFlashAttribute("success", "Expense added successfully!");
        return "redirect:/expenses";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         @ModelAttribute Expense expense,
                         @RequestParam(required = false) Long categoryId,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        Expense existing = expenseService.findById(id);
        existing.setAmount(expense.getAmount());
        existing.setDescription(expense.getDescription());
        existing.setDate(expense.getDate());
        existing.setExpenseTag(expense.getExpenseTag());
        existing.setIsRecurring(expense.getIsRecurring());
        existing.setLocation(expense.getLocation());
        if (categoryId != null) existing.setCategory(categoryService.findById(categoryId));
        expenseService.update(existing);
        userActivityService.log(user, "Updated expense ID: " + id, UserActivity.ActivityModule.EXPENSE);
        redirectAttributes.addFlashAttribute("success", "Expense updated successfully!");
        return "redirect:/expenses";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        expenseService.delete(id);
        userActivityService.log(user, "Deleted expense ID: " + id, UserActivity.ActivityModule.EXPENSE);
        redirectAttributes.addFlashAttribute("success", "Expense deleted.");
        return "redirect:/expenses";
    }

    @GetMapping("/api/monthly-trend")
    @ResponseBody
    public List<Object[]> monthlyTrend(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return expenseService.getMonthlyTrend(user.getId(), LocalDate.now().getYear());
    }

    @GetMapping("/api/category-summary")
    @ResponseBody
    public List<Object[]> categorySummary(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        LocalDate now = LocalDate.now();
        return expenseService.getCategoryWiseSummary(user.getId(), now.getMonthValue(), now.getYear());
    }
}
