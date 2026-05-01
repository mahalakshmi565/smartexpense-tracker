package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String icon;

    @Column(name = "budget_limit_default")
    private Double budgetLimitDefault;

    @Enumerated(EnumType.STRING)
    @Column(name = "category_type")
    private CategoryType categoryType = CategoryType.NON_ESSENTIAL;

    @Column(name = "color_code", length = 20)
    private String colorCode;

    @Column(name = "is_default")
    private Boolean isDefault = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Expense> expenses;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isDefault == null) isDefault = false;
    }

    public Category() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Category c = new Category();
        public Builder user(User v)                   { c.user = v; return this; }
        public Builder name(String v)                 { c.name = v; return this; }
        public Builder icon(String v)                 { c.icon = v; return this; }
        public Builder budgetLimitDefault(Double v)   { c.budgetLimitDefault = v; return this; }
        public Builder categoryType(CategoryType v)   { c.categoryType = v; return this; }
        public Builder colorCode(String v)            { c.colorCode = v; return this; }
        public Builder isDefault(Boolean v)           { c.isDefault = v; return this; }
        public Category build()                       { return c; }
    }

    public Long getId()                           { return id; }
    public void setId(Long v)                     { this.id = v; }
    public User getUser()                         { return user; }
    public void setUser(User v)                   { this.user = v; }
    public String getName()                       { return name; }
    public void setName(String v)                 { this.name = v; }
    public String getIcon()                       { return icon; }
    public void setIcon(String v)                 { this.icon = v; }
    public Double getBudgetLimitDefault()         { return budgetLimitDefault; }
    public void setBudgetLimitDefault(Double v)   { this.budgetLimitDefault = v; }
    public CategoryType getCategoryType()         { return categoryType; }
    public void setCategoryType(CategoryType v)   { this.categoryType = v; }
    public String getColorCode()                  { return colorCode; }
    public void setColorCode(String v)            { this.colorCode = v; }
    public Boolean getIsDefault()                 { return isDefault; }
    public void setIsDefault(Boolean v)           { this.isDefault = v; }
    public LocalDateTime getCreatedAt()           { return createdAt; }

    public enum CategoryType { ESSENTIAL, NON_ESSENTIAL }
}
