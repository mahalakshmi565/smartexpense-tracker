package com.smartexpense.tracker.config;

import com.smartexpense.tracker.model.User;
import com.smartexpense.tracker.repository.CategoryRepository;
import com.smartexpense.tracker.repository.UserRepository;
import com.smartexpense.tracker.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           CategoryRepository categoryRepository, UserService userService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        // Create default admin if not exists
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@smartexpense.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .fullName("System Admin")
                    .preferredCurrency("INR")
                    .financialGoal(User.FinancialGoal.SAVE_MORE)
                    .riskLevel(User.RiskLevel.LOW)
                    .isActive(true)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin created: admin / admin123");
        }

        // Create demo user if not exists, and seed categories
        if (userRepository.findByUsername("demo").isEmpty()) {
            User demo = User.builder()
                    .username("demo")
                    .email("demo@smartexpense.com")
                    .password(passwordEncoder.encode("demo123"))
                    .role(User.Role.USER)
                    .fullName("Demo User")
                    .preferredCurrency("INR")
                    .financialGoal(User.FinancialGoal.SAVE_MORE)
                    .riskLevel(User.RiskLevel.LOW)
                    .isActive(true)
                    .build();
            userRepository.save(demo);
            // Seed default categories for demo user
            userService.createDefaultCategoriesPublic(demo);
            System.out.println("Demo user created: demo / demo123");
        } else {
            // Ensure existing demo user has categories
            userRepository.findByUsername("demo").ifPresent(demo -> {
                if (categoryRepository.findByUserIdOrderByNameAsc(demo.getId()).isEmpty()) {
                    userService.createDefaultCategoriesPublic(demo);
                    System.out.println("Categories seeded for existing demo user");
                }
            });
        }
    }
}
