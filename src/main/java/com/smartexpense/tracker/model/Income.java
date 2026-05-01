package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "income")
public class Income {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double amount;

    @Column(length = 100)
    private String source;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "income_type")
    private IncomeType incomeType = IncomeType.FIXED;

    @Enumerated(EnumType.STRING)
    private RecurringStatus recurring = RecurringStatus.NO;

    @Column(length = 255)
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (incomeType == null) incomeType = IncomeType.FIXED;
        if (recurring == null) recurring = RecurringStatus.NO;
    }

    public Income() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Income i = new Income();
        public Builder user(User v)               { i.user = v; return this; }
        public Builder amount(Double v)           { i.amount = v; return this; }
        public Builder source(String v)           { i.source = v; return this; }
        public Builder date(LocalDate v)          { i.date = v; return this; }
        public Builder incomeType(IncomeType v)   { i.incomeType = v; return this; }
        public Builder recurring(RecurringStatus v){ i.recurring = v; return this; }
        public Builder description(String v)      { i.description = v; return this; }
        public Income build()                     { return i; }
    }

    public Long getId()                     { return id; }
    public void setId(Long v)               { this.id = v; }
    public User getUser()                   { return user; }
    public void setUser(User v)             { this.user = v; }
    public Double getAmount()               { return amount; }
    public void setAmount(Double v)         { this.amount = v; }
    public String getSource()               { return source; }
    public void setSource(String v)         { this.source = v; }
    public LocalDate getDate()              { return date; }
    public void setDate(LocalDate v)        { this.date = v; }
    public IncomeType getIncomeType()       { return incomeType; }
    public void setIncomeType(IncomeType v) { this.incomeType = v; }
    public RecurringStatus getRecurring()   { return recurring; }
    public void setRecurring(RecurringStatus v){ this.recurring = v; }
    public String getDescription()          { return description; }
    public void setDescription(String v)    { this.description = v; }
    public LocalDateTime getCreatedAt()     { return createdAt; }

    public enum IncomeType       { FIXED, VARIABLE, PASSIVE }
    public enum RecurringStatus  { YES, NO }
}
