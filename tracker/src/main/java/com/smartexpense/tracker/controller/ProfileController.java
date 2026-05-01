package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.config.WebConfig;
import com.smartexpense.tracker.model.User;
import com.smartexpense.tracker.model.UserActivity;
import com.smartexpense.tracker.service.UserActivityService;
import com.smartexpense.tracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final UserActivityService userActivityService;

    /** Allowed image MIME types for profile picture uploads. */
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    public ProfileController(UserService userService, UserActivityService userActivityService) {
        this.userService = userService;
        this.userActivityService = userActivityService;
    }

    // ── View Profile ──────────────────────────────────────────────────────────
    @GetMapping
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "profile");
        return "user/profile";
    }

    // ── Edit Profile POST ─────────────────────────────────────────────────────
    @PostMapping("/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam(required = false) String fullName,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) Integer age,
                                @RequestParam(required = false) String occupation,
                                @RequestParam(required = false) String bio,
                                @RequestParam(required = false) MultipartFile profilePictureFile,
                                RedirectAttributes redirectAttributes) {

        User user = userService.findByUsername(userDetails.getUsername());
        String picturePath = user.getProfilePicture(); // preserve existing unless replaced

        // ── File upload handling with full validation ─────────────────────────
        if (profilePictureFile != null && !profilePictureFile.isEmpty()) {
            // Validate MIME type
            String contentType = profilePictureFile.getContentType();
            if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
                redirectAttributes.addFlashAttribute("error",
                        "Invalid file type. Please upload a JPG, PNG, GIF, or WebP image.");
                redirectAttributes.addFlashAttribute("activeTab", "profile");
                return "redirect:/profile";
            }

            // Validate file size (5 MB max)
            if (profilePictureFile.getSize() > 5 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute("error",
                        "File too large. Maximum allowed size is 5 MB.");
                redirectAttributes.addFlashAttribute("activeTab", "profile");
                return "redirect:/profile";
            }

            try {
                // Build a safe, null-proof filename
                String originalName = profilePictureFile.getOriginalFilename();
                String safeName = (originalName != null && !originalName.isBlank())
                        ? originalName.replaceAll("[^a-zA-Z0-9._-]", "_")
                        : "picture";

                String filename = "user_" + user.getId() + "_" +
                        System.currentTimeMillis() + "_" + safeName;

                // Resolve absolute destination path
                Path destDir = Paths.get(WebConfig.UPLOAD_PROFILES_DIR)
                        .toAbsolutePath().normalize();
                Files.createDirectories(destDir);   // ensure dir exists
                Path dest = destDir.resolve(filename);

                Files.copy(profilePictureFile.getInputStream(), dest,
                        StandardCopyOption.REPLACE_EXISTING);

                // Store a web-accessible relative path
                picturePath = "/uploads/profile-pictures/" + filename;

            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error",
                        "File upload failed. Please try again. (" + e.getMessage() + ")");
                redirectAttributes.addFlashAttribute("activeTab", "profile");
                return "redirect:/profile";
            }
        }

        // ── Validate email ────────────────────────────────────────────────────
        if (email == null || email.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Email cannot be empty.");
            redirectAttributes.addFlashAttribute("activeTab", "profile");
            return "redirect:/profile";
        }

        // ── Validate age ──────────────────────────────────────────────────────
        if (age != null && (age < 1 || age > 120)) {
            redirectAttributes.addFlashAttribute("error", "Age must be between 1 and 120.");
            redirectAttributes.addFlashAttribute("activeTab", "profile");
            return "redirect:/profile";
        }

        try {
            userService.updateProfileFields(user.getId(), fullName, email, age, occupation, bio, picturePath);
            userActivityService.log(user, "Updated profile", UserActivity.ActivityModule.PROFILE);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (Exception e) {
            String msg = e.getMessage();
            redirectAttributes.addFlashAttribute("error",
                    msg != null ? msg : "An error occurred while updating your profile.");
        }
        redirectAttributes.addFlashAttribute("activeTab", "profile");
        return "redirect:/profile";
    }

    // ── Change Password ───────────────────────────────────────────────────────
    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute("activeTab", "password");

        // Validate inputs before hitting the service
        if (oldPassword == null || oldPassword.isBlank()) {
            redirectAttributes.addFlashAttribute("pwdError", "Current password is required.");
            return "redirect:/profile";
        }
        if (newPassword == null || newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("pwdError",
                    "New password must be at least 6 characters.");
            return "redirect:/profile";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("pwdError",
                    "New passwords do not match. Please re-enter.");
            return "redirect:/profile";
        }

        User user = userService.findByUsername(userDetails.getUsername());
        try {
            userService.changePassword(user.getId(), oldPassword, newPassword);
            userActivityService.log(user, "Changed password", UserActivity.ActivityModule.PROFILE);
            redirectAttributes.addFlashAttribute("pwdSuccess",
                    "Password changed successfully! Your new password is active.");
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            redirectAttributes.addFlashAttribute("pwdError",
                    msg != null ? msg : "Failed to change password. Please try again.");
        }
        return "redirect:/profile";
    }

    // ── Forgot Password (GET — no auth required) ──────────────────────────────
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "user/forgot-password";
    }

    // ── Forgot Password (POST — no auth required) ─────────────────────────────
    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam(required = false) String usernameOrEmail,
                                 @RequestParam(required = false) String newPassword,
                                 @RequestParam(required = false) String confirmPassword,
                                 RedirectAttributes redirectAttributes) {

        // Blank input check
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("error",
                    "Please enter your username or email address.");
            return "redirect:/profile/forgot-password";
        }
        if (newPassword == null || newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("error",
                    "New password must be at least 6 characters.");
            return "redirect:/profile/forgot-password";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error",
                    "Passwords do not match. Please re-enter.");
            return "redirect:/profile/forgot-password";
        }

        try {
            userService.resetPassword(usernameOrEmail.trim(), newPassword);
            redirectAttributes.addFlashAttribute("success",
                    "Password reset successfully! Please login with your new password.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            redirectAttributes.addFlashAttribute("error",
                    msg != null ? msg : "User not found. Please check your username or email.");
            return "redirect:/profile/forgot-password";
        }
    }

    // ── Privacy Settings ──────────────────────────────────────────────────────
    @PostMapping("/privacy")
    public String updatePrivacy(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam(defaultValue = "false") boolean allowAdminViewIncome,
                                @RequestParam(defaultValue = "false") boolean allowAdminViewExpenses,
                                RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        try {
            userService.updatePrivacySettings(user.getId(), allowAdminViewIncome, allowAdminViewExpenses);
            userActivityService.log(user, "Updated privacy settings", UserActivity.ActivityModule.PROFILE);
            redirectAttributes.addFlashAttribute("privacySuccess",
                    "Privacy settings saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Failed to save privacy settings. Please try again.");
        }
        redirectAttributes.addFlashAttribute("activeTab", "privacy");
        return "redirect:/profile";
    }
}

