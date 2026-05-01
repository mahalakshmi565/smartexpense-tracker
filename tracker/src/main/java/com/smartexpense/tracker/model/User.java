package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Column(name = "preferred_currency", length = 10)
    private String preferredCurrency = "INR";

    @Column(name = "monthly_income_estimate")
    private Double monthlyIncomeEstimate;

    @Enumerated(EnumType.STRING)
    @Column(name = "financial_goal")
    private FinancialGoal financialGoal = FinancialGoal.SAVE_MORE;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level")
    private RiskLevel riskLevel = RiskLevel.LOW;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "profile_picture", length = 255)
    private String profilePicture;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "age")
    private Integer age;

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "bio", length = 255)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_type", columnDefinition = "VARCHAR(20) DEFAULT 'FREE'")
    private SubscriptionType subscriptionType = SubscriptionType.FREE;

    @Column(name = "allow_admin_view_income", columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean allowAdminViewIncome = true;

    @Column(name = "allow_admin_view_expenses", columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean allowAdminViewExpenses = true;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Expense> expenses;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Income> incomes;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Budget> budgets;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AiInsight> aiInsights;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (role == null) role = Role.USER;
        if (preferredCurrency == null) preferredCurrency = "INR";
        if (isActive == null) isActive = true;
        if (subscriptionType == null) subscriptionType = SubscriptionType.FREE;
        if (allowAdminViewIncome == null) allowAdminViewIncome = true;
        if (allowAdminViewExpenses == null) allowAdminViewExpenses = true;
    }

    public User() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final User u = new User();
        public Builder username(String v)               { u.username = v; return this; }
        public Builder email(String v)                  { u.email = v; return this; }
        public Builder password(String v)               { u.password = v; return this; }
        public Builder role(Role v)                     { u.role = v; return this; }
        public Builder fullName(String v)               { u.fullName = v; return this; }
        public Builder preferredCurrency(String v)      { u.preferredCurrency = v; return this; }
        public Builder financialGoal(FinancialGoal v)   { u.financialGoal = v; return this; }
        public Builder riskLevel(RiskLevel v)           { u.riskLevel = v; return this; }
        public Builder monthlyIncomeEstimate(Double v)  { u.monthlyIncomeEstimate = v; return this; }
        public Builder isActive(Boolean v)              { u.isActive = v; return this; }
        public User build() { return u; }
    }

    // ── Getters & Setters ──────────────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String v) { this.username = v; }

    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }

    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }

    public Role getRole() { return role; }
    public void setRole(Role v) { this.role = v; }

    public String getPreferredCurrency() { return preferredCurrency; }
    public void setPreferredCurrency(String v) { this.preferredCurrency = v; }

    public Double getMonthlyIncomeEstimate() { return monthlyIncomeEstimate; }
    public void setMonthlyIncomeEstimate(Double v) { this.monthlyIncomeEstimate = v; }

    public FinancialGoal getFinancialGoal() { return financialGoal; }
    public void setFinancialGoal(FinancialGoal v) { this.financialGoal = v; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel v) { this.riskLevel = v; }

    public String getFullName() { return fullName; }
    public void setFullName(String v) { this.fullName = v; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String v) { this.phoneNumber = v; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String v) { this.profilePicture = v; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean v) { this.isActive = v; }

    // ✅ NEW METHODS (IMPORTANT)

    public boolean isBlocked() {
        return isActive != null && !isActive;
    }

    public void setBlocked(boolean blocked) {
        this.isActive = !blocked;
    }

    // ─────────────────────────────────────────

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime v) { this.lastLogin = v; }

    public Integer getAge() { return age; }
    public void setAge(Integer v) { this.age = v; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String v) { this.occupation = v; }

    public String getBio() { return bio; }
    public void setBio(String v) { this.bio = v; }

    public SubscriptionType getSubscriptionType(){ return subscriptionType != null ? subscriptionType : SubscriptionType.FREE; }
    public void setSubscriptionType(SubscriptionType v){ this.subscriptionType = v; }

    public Boolean getAllowAdminViewIncome(){ return allowAdminViewIncome != null ? allowAdminViewIncome : true; }
    public void setAllowAdminViewIncome(Boolean v){ this.allowAdminViewIncome = v; }

    public Boolean getAllowAdminViewExpenses(){ return allowAdminViewExpenses != null ? allowAdminViewExpenses : true; }
    public void setAllowAdminViewExpenses(Boolean v){ this.allowAdminViewExpenses = v; }

    public enum Role { USER, ADMIN }
    public enum FinancialGoal { SAVE_MORE, CONTROL_SPENDING, INVEST }
    public enum RiskLevel { LOW, MEDIUM, HIGH }
    public enum SubscriptionType { FREE, PREMIUM }
}