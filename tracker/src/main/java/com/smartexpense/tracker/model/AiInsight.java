package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_insights")
public class AiInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "insight_type", nullable = false)
    private InsightType insightType;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "is_read")
    private Boolean isRead = false;

    @Column(name = "category_name", length = 100)
    private String categoryName;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) isRead = false;
    }

    public AiInsight() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final AiInsight a = new AiInsight();
        public Builder user(User v)              { a.user = v; return this; }
        public Builder insightType(InsightType v){ a.insightType = v; return this; }
        public Builder message(String v)         { a.message = v; return this; }
        public Builder confidenceScore(Double v) { a.confidenceScore = v; return this; }
        public Builder isRead(Boolean v)         { a.isRead = v; return this; }
        public Builder categoryName(String v)    { a.categoryName = v; return this; }
        public AiInsight build()                 { return a; }
    }

    public Long getId()                       { return id; }
    public User getUser()                     { return user; }
    public void setUser(User v)               { this.user = v; }
    public InsightType getInsightType()       { return insightType; }
    public void setInsightType(InsightType v) { this.insightType = v; }
    public String getMessage()                { return message; }
    public void setMessage(String v)          { this.message = v; }
    public Double getConfidenceScore()        { return confidenceScore; }
    public void setConfidenceScore(Double v)  { this.confidenceScore = v; }
    public Boolean getIsRead()                { return isRead; }
    public void setIsRead(Boolean v)          { this.isRead = v; }
    public String getCategoryName()           { return categoryName; }
    public void setCategoryName(String v)     { this.categoryName = v; }
    public LocalDateTime getCreatedAt()       { return createdAt; }

    public enum InsightType { SPENDING_PATTERN, ANOMALY, PREDICTION, RECOMMENDATION, BUDGET_WARNING }
}
