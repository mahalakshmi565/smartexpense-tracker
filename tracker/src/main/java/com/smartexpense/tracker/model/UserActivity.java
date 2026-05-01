package com.smartexpense.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_activity")
public class UserActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String action;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityModule module;

    @Column(length = 500)
    private String metadata;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }

    public UserActivity() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final UserActivity a = new UserActivity();
        public Builder user(User v)               { a.user = v; return this; }
        public Builder action(String v)           { a.action = v; return this; }
        public Builder module(ActivityModule v)   { a.module = v; return this; }
        public Builder metadata(String v)         { a.metadata = v; return this; }
        public Builder ipAddress(String v)        { a.ipAddress = v; return this; }
        public UserActivity build()               { return a; }
    }

    public Long getId()                       { return id; }
    public User getUser()                     { return user; }
    public void setUser(User v)               { this.user = v; }
    public String getAction()                 { return action; }
    public void setAction(String v)           { this.action = v; }
    public ActivityModule getModule()         { return module; }
    public void setModule(ActivityModule v)   { this.module = v; }
    public String getMetadata()               { return metadata; }
    public void setMetadata(String v)         { this.metadata = v; }
    public LocalDateTime getTimestamp()       { return timestamp; }
    public String getIpAddress()              { return ipAddress; }

    public enum ActivityModule { EXPENSE, INCOME, BUDGET, CATEGORY, SAVINGS, AI, CHART, AUTH, ADMIN, PROFILE, SUBSCRIPTION }
}
