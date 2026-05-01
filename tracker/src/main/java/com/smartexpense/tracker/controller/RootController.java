package com.smartexpense.tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RootController {

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    // Fix: Spring Security default redirect is /login — forward to our custom login page
    @GetMapping("/login")
    public String loginRedirect() {
        return "redirect:/auth/login";
    }
}
