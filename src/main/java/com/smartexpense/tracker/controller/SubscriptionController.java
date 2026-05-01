package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.User;
import com.smartexpense.tracker.model.UserActivity;
import com.smartexpense.tracker.service.UserActivityService;
import com.smartexpense.tracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subscription")
public class SubscriptionController {

    private final UserService userService;
    private final UserActivityService userActivityService;

    public SubscriptionController(UserService userService, UserActivityService userActivityService) {
        this.userService = userService;
        this.userActivityService = userActivityService;
    }

    @GetMapping
    public String subscriptionPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        return "user/subscription";
    }

    /**
     * Mock upgrade - simulates payment, instantly upgrades to PREMIUM.
     * No real payment gateway. Validates that dummy card fields are filled.
     */
    @PostMapping("/upgrade")
    public String upgrade(@AuthenticationPrincipal UserDetails userDetails,
                          @RequestParam(required = false) String cardName,
                          @RequestParam(required = false) String cardNumber,
                          RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());

        // Already premium? nothing to do
        if (user.getSubscriptionType() == User.SubscriptionType.PREMIUM) {
            redirectAttributes.addFlashAttribute("info", "You are already a Premium member!");
            return "redirect:/subscription";
        }

        // --- Mock-payment validation ---
        if (cardName == null || cardName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please enter the cardholder name.");
            return "redirect:/subscription";
        }
        if (cardNumber == null || cardNumber.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Please enter a card number.");
            return "redirect:/subscription";
        }
        // Strip spaces/dashes and check digit count (13-19 digits covers Visa, Mastercard, Amex etc.)
        String digitsOnly = cardNumber.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 12 || digitsOnly.length() > 19) {
            redirectAttributes.addFlashAttribute("error",
                    "Invalid card number. Please enter a valid 12-19 digit card number.");
            return "redirect:/subscription";
        }

        userService.upgradeToPremium(user.getId());
        userActivityService.log(user, "Upgraded to PREMIUM subscription",
                UserActivity.ActivityModule.SUBSCRIPTION);
        redirectAttributes.addFlashAttribute("success",
                "Welcome to Premium! All advanced features are now unlocked.");
        return "redirect:/subscription";
    }

    /**
     * Downgrade back to FREE.
     */
    @PostMapping("/downgrade")
    public String downgrade(@AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        userService.downgradeToFree(user.getId());
        userActivityService.log(user, "Downgraded to FREE subscription", UserActivity.ActivityModule.SUBSCRIPTION);
        redirectAttributes.addFlashAttribute("success", "Downgraded to Free plan.");
        return "redirect:/subscription";
    }
}

