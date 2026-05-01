package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        // Fetch BEFORE marking as read so the template can show "NEW" badges
        List<Notification> notifications = notificationService.getByUser(user.getId());
        model.addAttribute("notifications", notifications);
        model.addAttribute("user", user);
        // Mark all read after fetching (so this visit clears the badge count)
        notificationService.markAllRead(user.getId());
        return "user/notifications";
    }

    @GetMapping("/api/unread-count")
    @ResponseBody
    public long unreadCount(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return notificationService.getUnreadCount(user.getId());
    }

    @GetMapping("/mark-all-read")
    public String markAllRead(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        notificationService.markAllRead(user.getId());
        return "redirect:/notifications";
    }
}
