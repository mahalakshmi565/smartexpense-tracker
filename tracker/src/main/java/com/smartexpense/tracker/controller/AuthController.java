package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import com.smartexpense.tracker.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.smartexpense.tracker.model.AccessRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.smartexpense.tracker.repository.AccessRequestRepository;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AccessRequestRepository accessRequestRepository;

    public AuthController(UserService userService,
            AccessRequestRepository accessRequestRepository) {
	this.userService = userService;
	this.accessRequestRepository = accessRequestRepository;
	}

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String expired,
                            Model model) {
        if (error != null) model.addAttribute("error", "Invalid username or password.");
        if (logout != null) model.addAttribute("message", "You have been logged out successfully.");
        if (expired != null) model.addAttribute("message", "Your session has expired. Please login again.");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        User user = new User();
        user.setFinancialGoal(User.FinancialGoal.SAVE_MORE);
        user.setPreferredCurrency("INR");
        user.setRiskLevel(User.RiskLevel.LOW);
        model.addAttribute("user", user);
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        try {
            userService.register(user);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please login.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
    @PostMapping("/request-access")
    public String requestAccess(@RequestParam String username,
                               @RequestParam String message) {

        User user = userService.findByUsername(username);

        AccessRequest req = new AccessRequest();
        req.setUser(user);
        req.setMessage(message);

        accessRequestRepository.save(req);

        return "redirect:/auth/login?requested";
    }
}
