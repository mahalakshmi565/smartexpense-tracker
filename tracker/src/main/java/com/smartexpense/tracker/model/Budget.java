package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "total_budget", nullable = false)
    private Double totalBudget;

    @Column(name = "used_amount")
    private Double usedAmount = 0.0;

    @Column(name = "remaining_amount")
    private Double remainingAmount;

    @Column(name = "alert_sent")
    private Boolean alertSent = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (usedAmount == null) usedAmount = 0.0;
        if (remainingAmount == null) remainingAmount = totalBudget;
        if (alertSent == null) alertSent = false;
    }

    public Budget() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Budget b = new Budget();
        public Builder user(User v)            { b.user = v; return this; }
        public Builder category(Category v)    { b.category = v; return this; }
        public Builder month(Integer v)        { b.month = v; return this; }
        public Builder year(Integer v)         { b.year = v; return this; }
        public Builder totalBudget(Double v)   { b.totalBudget = v; return this; }
        public Builder usedAmount(Double v)    { b.usedAmount = v; return this; }
        public Builder remainingAmount(Double v){ b.remainingAmount = v; return this; }
        public Budget build()                  { return b; }
    }

    public Long getId()                      { return id; }
    public void setId(Long v)                { this.id = v; }
    public User getUser()                    { return user; }
    public void setUser(User v)              { this.user = v; }
    public Category getCategory()            { return category; }
    public void setCategory(Category v)      { this.category = v; }
    public Integer getMonth()                { return month; }
    public void setMonth(Integer v)          { this.month = v; }
    public Integer getYear()                 { return year; }
    public void setYear(Integer v)           { this.year = v; }
    public Double getTotalBudget()           { return totalBudget; }
    public void setTotalBudget(Double v)     { this.totalBudget = v; }
    public Double getUsedAmount()            { return usedAmount; }
    public void setUsedAmount(Double v)      { this.usedAmount = v; }
    public Double getRemainingAmount()       { return remainingAmount; }
    public void setRemainingAmount(Double v) { this.remainingAmount = v; }
    public Boolean getAlertSent()            { return alertSent; }
    public void setAlertSent(Boolean v)      { this.alertSent = v; }
    public LocalDateTime getCreatedAt()      { return createdAt; }
}
