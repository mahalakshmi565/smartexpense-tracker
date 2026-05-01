package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(name = "is_read")
    private Boolean isRead = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) isRead = false;
    }

    public Notification() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Notification n = new Notification();
        public Builder user(User v)               { n.user = v; return this; }
        public Builder message(String v)          { n.message = v; return this; }
        public Builder type(NotificationType v)   { n.type = v; return this; }
        public Builder isRead(Boolean v)          { n.isRead = v; return this; }
        public Notification build()               { return n; }
    }

    public Long getId()                      { return id; }
    public User getUser()                    { return user; }
    public void setUser(User v)              { this.user = v; }
    public String getMessage()               { return message; }
    public void setMessage(String v)         { this.message = v; }
    public NotificationType getType()        { return type; }
    public void setType(NotificationType v)  { this.type = v; }
    public Boolean getIsRead()               { return isRead; }
    public void setIsRead(Boolean v)         { this.isRead = v; }
    public LocalDateTime getCreatedAt()      { return createdAt; }

    public enum NotificationType { BUDGET_ALERT, AI_SUGGESTION, MOTIVATION, REWARD, SYSTEM }
}
