package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;
    private final UserActivityService userActivityService;

    public CategoryController(CategoryService categoryService, UserService userService,
                              UserActivityService userActivityService) {
        this.categoryService = categoryService;
        this.userService = userService;
        this.userActivityService = userActivityService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("categories", categoryService.getByUser(user.getId()));
        model.addAttribute("newCategory", new Category());
        model.addAttribute("user", user);
        return "user/categories";
    }

    @PostMapping("/add")
    public String add(@AuthenticationPrincipal UserDetails userDetails,
                      @ModelAttribute Category category,
                      RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        category.setUser(user);
        categoryService.save(category);
        userActivityService.log(user, "Added category: " + category.getName(), UserActivity.ActivityModule.CATEGORY);
        redirectAttributes.addFlashAttribute("success", "Category added!");
        return "redirect:/categories";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Category category,
                         RedirectAttributes redirectAttributes) {
        Category existing = categoryService.findById(id);
        existing.setName(category.getName());
        existing.setIcon(category.getIcon());
        existing.setCategoryType(category.getCategoryType());
        existing.setBudgetLimitDefault(category.getBudgetLimitDefault());
        existing.setColorCode(category.getColorCode());
        categoryService.update(existing);
        redirectAttributes.addFlashAttribute("success", "Category updated!");
        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        categoryService.delete(id);
        userActivityService.log(user, "Deleted category ID: " + id, UserActivity.ActivityModule.CATEGORY);
        redirectAttributes.addFlashAttribute("success", "Category deleted.");
        return "redirect:/categories";
    }
}
