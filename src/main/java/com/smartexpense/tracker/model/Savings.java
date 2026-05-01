package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "savings")
public class Savings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "saved_amount")
    private Double savedAmount = 0.0;

    @Column(name = "reward_points")
    private Integer rewardPoints = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "achievement_level")
    private AchievementLevel achievementLevel = AchievementLevel.BRONZE;

    @Column(name = "total_income")
    private Double totalIncome = 0.0;

    @Column(name = "total_expense")
    private Double totalExpense = 0.0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (savedAmount == null) savedAmount = 0.0;
        if (rewardPoints == null) rewardPoints = 0;
        if (achievementLevel == null) achievementLevel = AchievementLevel.BRONZE;
    }

    public Savings() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Savings s = new Savings();
        public Builder user(User v)                    { s.user = v; return this; }
        public Builder month(Integer v)                { s.month = v; return this; }
        public Builder year(Integer v)                 { s.year = v; return this; }
        public Builder savedAmount(Double v)           { s.savedAmount = v; return this; }
        public Builder totalIncome(Double v)           { s.totalIncome = v; return this; }
        public Builder totalExpense(Double v)          { s.totalExpense = v; return this; }
        public Builder rewardPoints(Integer v)         { s.rewardPoints = v; return this; }
        public Builder achievementLevel(AchievementLevel v) { s.achievementLevel = v; return this; }
        public Savings build()                         { return s; }
    }

    public Long getId()                              { return id; }
    public User getUser()                            { return user; }
    public void setUser(User v)                      { this.user = v; }
    public Integer getMonth()                        { return month; }
    public void setMonth(Integer v)                  { this.month = v; }
    public Integer getYear()                         { return year; }
    public void setYear(Integer v)                   { this.year = v; }
    public Double getSavedAmount()                   { return savedAmount; }
    public void setSavedAmount(Double v)             { this.savedAmount = v; }
    public Integer getRewardPoints()                 { return rewardPoints; }
    public void setRewardPoints(Integer v)           { this.rewardPoints = v; }
    public AchievementLevel getAchievementLevel()    { return achievementLevel; }
    public void setAchievementLevel(AchievementLevel v){ this.achievementLevel = v; }
    public Double getTotalIncome()                   { return totalIncome; }
    public void setTotalIncome(Double v)             { this.totalIncome = v; }
    public Double getTotalExpense()                  { return totalExpense; }
    public void setTotalExpense(Double v)            { this.totalExpense = v; }
    public LocalDateTime getCreatedAt()              { return createdAt; }

    public enum AchievementLevel { BRONZE, SILVER, GOLD }
}
