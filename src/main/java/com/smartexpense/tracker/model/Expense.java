package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
public class Expense {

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
    private Double amount;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "is_recurring")
    private RecurringStatus isRecurring = RecurringStatus.NO;

    @Enumerated(EnumType.STRING)
    @Column(name = "expense_tag")
    private ExpenseTag expenseTag = ExpenseTag.NEED;

    @Column(length = 100)
    private String location;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRecurring == null) isRecurring = RecurringStatus.NO;
        if (expenseTag == null) expenseTag = ExpenseTag.NEED;
    }

    public Expense() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Expense e = new Expense();
        public Builder user(User v)                { e.user = v; return this; }
        public Builder category(Category v)        { e.category = v; return this; }
        public Builder amount(Double v)            { e.amount = v; return this; }
        public Builder description(String v)       { e.description = v; return this; }
        public Builder date(LocalDate v)           { e.date = v; return this; }
        public Builder isRecurring(RecurringStatus v) { e.isRecurring = v; return this; }
        public Builder expenseTag(ExpenseTag v)    { e.expenseTag = v; return this; }
        public Builder location(String v)          { e.location = v; return this; }
        public Expense build()                     { return e; }
    }

    public Long getId()                          { return id; }
    public void setId(Long v)                    { this.id = v; }
    public User getUser()                        { return user; }
    public void setUser(User v)                  { this.user = v; }
    public Category getCategory()                { return category; }
    public void setCategory(Category v)          { this.category = v; }
    public Double getAmount()                    { return amount; }
    public void setAmount(Double v)              { this.amount = v; }
    public String getDescription()               { return description; }
    public void setDescription(String v)         { this.description = v; }
    public LocalDate getDate()                   { return date; }
    public void setDate(LocalDate v)             { this.date = v; }
    public RecurringStatus getIsRecurring()      { return isRecurring; }
    public void setIsRecurring(RecurringStatus v){ this.isRecurring = v; }
    public ExpenseTag getExpenseTag()            { return expenseTag; }
    public void setExpenseTag(ExpenseTag v)      { this.expenseTag = v; }
    public String getLocation()                  { return location; }
    public void setLocation(String v)            { this.location = v; }
    public LocalDateTime getCreatedAt()          { return createdAt; }

    public enum RecurringStatus { YES, NO }
    public enum ExpenseTag      { NEED, WANT, LUXURY }
}
