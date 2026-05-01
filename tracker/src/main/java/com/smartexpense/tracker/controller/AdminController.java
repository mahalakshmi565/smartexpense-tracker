package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.smartexpense.tracker.repository.AccessRequestRepository;
import com.smartexpense.tracker.model.AccessRequest;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final BudgetService budgetService;
    private final SavingsService savingsService;
    private final AiInsightService aiInsightService;
    private final NotificationService notificationService;
    private final UserActivityService userActivityService;
    private AccessRequestRepository accessRequestRepository;

    public AdminController(UserService userService, ExpenseService expenseService,
                           IncomeService incomeService, BudgetService budgetService,
                           SavingsService savingsService, AiInsightService aiInsightService,
                           NotificationService notificationService, UserActivityService userActivityService, AccessRequestRepository accessRequestRepository) {
        this.userService = userService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
        this.budgetService = budgetService;
        this.savingsService = savingsService;
        this.aiInsightService = aiInsightService;
        this.notificationService = notificationService;
        this.userActivityService = userActivityService;
        this.accessRequestRepository = accessRequestRepository;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        List<User> users = userService.findAllUsers();
        long totalUsers = users.stream().filter(u -> u.getRole() == User.Role.USER).count();
        long adminCount = users.stream().filter(u -> u.getRole() == User.Role.ADMIN).count();
        model.addAttribute("users", users);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("adminCount", adminCount);
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String allUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @GetMapping("/user/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year  = now.getYear();

        boolean expensesHidden = !user.getAllowAdminViewExpenses();
        boolean incomeHidden   = !user.getAllowAdminViewIncome();

        List<Expense> expenses;
        List<Income>  incomes;
        double totalExpense = 0.0;
        double totalIncome  = 0.0;

        if (expensesHidden) {
            expenses = Collections.emptyList();
        } else {
            expenses     = expenseService.getByUser(user.getId());
            totalExpense = expenseService.getMonthlyTotal(user.getId(), month, year);
        }

        if (incomeHidden) {
            incomes = Collections.emptyList();
        } else {
            incomes     = incomeService.getByUser(user.getId());
            totalIncome = incomeService.getMonthlyTotal(user.getId(), month, year);
        }

        model.addAttribute("selectedUser",    user);
        model.addAttribute("expenses",        expenses);
        model.addAttribute("expensesHidden",  expensesHidden);
        model.addAttribute("incomes",         incomes);
        model.addAttribute("incomeHidden",    incomeHidden);
        model.addAttribute("budgets",         budgetService.getByUser(user.getId()));
        model.addAttribute("savings",         savingsService.getByUser(user.getId()));
        model.addAttribute("insights",        aiInsightService.getByUser(user.getId()));
        model.addAttribute("activities",      userActivityService.getAllActivity(user.getId()));
        model.addAttribute("notifications",   notificationService.getByUser(user.getId()));
        model.addAttribute("totalExpense",    totalExpense);
        model.addAttribute("totalIncome",     totalIncome);
        model.addAttribute("netBalance",      totalIncome - totalExpense);
        model.addAttribute("categoryData",
                expensesHidden ? Collections.emptyList()
                               : expenseService.getCategoryWiseSummary(user.getId(), month, year));
        return "admin/user-detail";
    }

    @PostMapping("/user/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             @org.springframework.security.core.annotation.AuthenticationPrincipal
                             org.springframework.security.core.userdetails.UserDetails principal,
                             RedirectAttributes redirectAttributes) {
        User targetUser = userService.findById(id);

        if (targetUser.getUsername().equals(principal.getUsername())) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete your own admin account.");
            return "redirect:/admin/users";
        }

        String deletedUsername = targetUser.getUsername();
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success",
                "User '" + deletedUsername + "' and all their data have been deleted successfully.");
        return "redirect:/admin/users";
    }

    // ✅ NEW: BLOCK USER
    @PostMapping("/user/{id}/block")
    public String blockUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.findById(id);
        user.setBlocked(true); // uses your helper method
        userService.save(user);

        redirectAttributes.addFlashAttribute("success", "User blocked successfully.");
        return "redirect:/admin/users";
    }

    // ✅ NEW: UNBLOCK USER
    @PostMapping("/user/{id}/unblock")
    public String unblockUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.findById(id);
        user.setBlocked(false);
        userService.save(user);

        redirectAttributes.addFlashAttribute("success", "User unblocked successfully.");
        return "redirect:/admin/users";
    }
    @GetMapping("/requests")
    public String viewRequests(Model model) {
        model.addAttribute("requests", accessRequestRepository.findAll());
        model.addAttribute("pendingCount",
        	    accessRequestRepository.countByStatus(AccessRequest.Status.PENDING));
        return "admin/requests";
        
    }
    @PostMapping("/requests/{id}/approve")
    public String approveRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        AccessRequest req = accessRequestRepository.findById(id).orElse(null);

        if (req != null) {

            // ✅ Unblock user
            User user = req.getUser();
            user.setBlocked(false);
            userService.save(user);

            // ✅ Update request status
            req.setStatus(AccessRequest.Status.APPROVED);
            accessRequestRepository.save(req);

            redirectAttributes.addFlashAttribute("success", "User approved and unblocked.");
        }

        return "redirect:/admin/requests";
    }
    @PostMapping("/requests/{id}/reject")
    public String rejectRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        AccessRequest req = accessRequestRepository.findById(id).orElse(null);

        if (req != null) {
        	req.setStatus(AccessRequest.Status.REJECTED);
            accessRequestRepository.save(req);

            redirectAttributes.addFlashAttribute("error", "Request rejected.");
        }

        return "redirect:/admin/requests";
    }
    @GetMapping("/pending-count")
    @ResponseBody
    public String getPendingCount() {
        return String.valueOf(
            accessRequestRepository.countByStatus(AccessRequest.Status.PENDING)
        );
    }
}