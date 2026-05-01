package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.Category;
import com.smartexpense.tracker.model.User;
import com.smartexpense.tracker.repository.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;
    private final SavingsRepository savingsRepository;
    private final NotificationRepository notificationRepository;
    private final AiInsightRepository aiInsightRepository;
    private final UserActivityRepository userActivityRepository;

    public UserService(UserRepository userRepository,
                       CategoryRepository categoryRepository,
                       PasswordEncoder passwordEncoder,
                       ExpenseRepository expenseRepository,
                       IncomeRepository incomeRepository,
                       BudgetRepository budgetRepository,
                       SavingsRepository savingsRepository,
                       NotificationRepository notificationRepository,
                       AiInsightRepository aiInsightRepository,
                       UserActivityRepository userActivityRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.budgetRepository = budgetRepository;
        this.savingsRepository = savingsRepository;
        this.notificationRepository = notificationRepository;
        this.aiInsightRepository = aiInsightRepository;
        this.userActivityRepository = userActivityRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        if (user.getIsActive() != null && !user.getIsActive()) {
            throw new RuntimeException("Your account is blocked by admin");
        }
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(), authorities);
    }

    @Transactional
    public User register(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank())
            throw new RuntimeException("Username is required");
        if (user.getEmail() == null || user.getEmail().isBlank())
            throw new RuntimeException("Email is required");
        if (user.getPassword() == null || user.getPassword().length() < 6)
            throw new RuntimeException("Password must be at least 6 characters");
        if (userRepository.existsByUsername(user.getUsername().trim()))
            throw new RuntimeException("Username '" + user.getUsername() + "' is already taken");
        if (userRepository.existsByEmail(user.getEmail().trim()))
            throw new RuntimeException("Email '" + user.getEmail() + "' is already registered");

        // Set safe defaults
        user.setUsername(user.getUsername().trim());
        user.setEmail(user.getEmail().trim());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.USER);
        user.setIsActive(true);
        if (user.getPreferredCurrency() == null) user.setPreferredCurrency("INR");
        if (user.getFinancialGoal() == null) user.setFinancialGoal(User.FinancialGoal.SAVE_MORE);
        if (user.getRiskLevel() == null) user.setRiskLevel(User.RiskLevel.LOW);

        User savedUser = userRepository.save(user);
        createDefaultCategories(savedUser);
        return savedUser;
    }

    public void createDefaultCategoriesPublic(User user) {
        createDefaultCategories(user);
    }

    private void createDefaultCategories(User user) {
        List<String[]> defaults = List.of(
            new String[]{"Food & Dining", "F", "#FF6B6B", "ESSENTIAL"},
            new String[]{"Transportation", "T", "#4ECDC4", "ESSENTIAL"},
            new String[]{"Shopping", "S", "#45B7D1", "NON_ESSENTIAL"},
            new String[]{"Entertainment", "E", "#96CEB4", "NON_ESSENTIAL"},
            new String[]{"Health & Medical", "H", "#FFEAA7", "ESSENTIAL"},
            new String[]{"Education", "Ed", "#DDA0DD", "ESSENTIAL"},
            new String[]{"Utilities", "U", "#98D8C8", "ESSENTIAL"},
            new String[]{"Travel", "Tr", "#F7DC6F", "NON_ESSENTIAL"},
            new String[]{"Personal Care", "P", "#AED6F1", "NON_ESSENTIAL"},
            new String[]{"Investment", "Inv", "#A9DFBF", "ESSENTIAL"}
        );
        for (String[] d : defaults) {
            Category cat = Category.builder()
                    .user(user)
                    .name(d[0])
                    .icon(d[1])
                    .colorCode(d[2])
                    .categoryType(Category.CategoryType.valueOf(d[3]))
                    .isDefault(true)
                    .build();
            categoryRepository.save(cat);
        }
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User updateProfile(User user) {
        return userRepository.save(user);
    }

    /**
     * Safe profile field update — only changes non-security fields.
     */
    @Transactional
    public void updateProfileFields(Long userId, String fullName, String email,
                                     Integer age, String occupation, String bio,
                                     String profilePicture) {
        userRepository.findById(userId).ifPresent(u -> {
            if (fullName != null && !fullName.isBlank()) u.setFullName(fullName.trim());
            if (email != null && !email.isBlank()) u.setEmail(email.trim());
            if (age != null && age > 0) u.setAge(age);
            if (occupation != null) u.setOccupation(occupation.trim());
            if (bio != null) u.setBio(bio.trim());
            if (profilePicture != null && !profilePicture.isBlank()) u.setProfilePicture(profilePicture.trim());
            userRepository.save(u);
        });
    }

    /**
     * Change password — validates old password before updating.
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = findById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("New password must be at least 6 characters.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Forgot password — resets password directly (no email required).
     */
    @Transactional
    public void resetPassword(String usernameOrEmail, String newPassword) {
        User user = userRepository.findByUsername(usernameOrEmail)
                .orElseGet(() -> userRepository.findByEmail(usernameOrEmail)
                        .orElseThrow(() -> new RuntimeException("No account found with that username or email.")));
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("New password must be at least 6 characters.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Update admin privacy settings.
     */
    @Transactional
    public void updatePrivacySettings(Long userId, boolean allowAdminViewIncome, boolean allowAdminViewExpenses) {
        userRepository.findById(userId).ifPresent(u -> {
            u.setAllowAdminViewIncome(allowAdminViewIncome);
            u.setAllowAdminViewExpenses(allowAdminViewExpenses);
            userRepository.save(u);
        });
    }

    // ── Subscription management ───────────────────────────────────────────────
    @Transactional
    public void upgradeToPremium(Long userId) {
        userRepository.findById(userId).ifPresent(u -> {
            u.setSubscriptionType(User.SubscriptionType.PREMIUM);
            userRepository.save(u);
        });
    }

    @Transactional
    public void downgradeToFree(Long userId) {
        userRepository.findById(userId).ifPresent(u -> {
            u.setSubscriptionType(User.SubscriptionType.FREE);
            userRepository.save(u);
        });
    }

    @Transactional
    public void updateLastLogin(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLastLogin(java.time.LocalDateTime.now());
            userRepository.save(u);
        });
    }

    /**
     * Fully deletes a user and all associated data.
     * Order matters: delete child rows before parent (user).
     */
    @Transactional
    public void deleteUser(Long userId) {
        // 1. Delete AI insights
        aiInsightRepository.deleteByUserId(userId);
        // 2. Delete activity logs
        userActivityRepository.deleteByUserId(userId);
        // 3. Delete notifications
        notificationRepository.deleteByUserId(userId);
        // 4. Delete expenses
        expenseRepository.deleteByUserId(userId);
        // 5. Delete income
        incomeRepository.deleteByUserId(userId);
        // 6. Delete budgets
        budgetRepository.deleteByUserId(userId);
        // 7. Delete savings
        savingsRepository.deleteByUserId(userId);
        // 8. Delete categories
        categoryRepository.deleteByUserId(userId);
        // 9. Finally delete user
        userRepository.deleteById(userId);
    }
 // ✅ ADD THIS METHOD (do not change anything else)
    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }
}
