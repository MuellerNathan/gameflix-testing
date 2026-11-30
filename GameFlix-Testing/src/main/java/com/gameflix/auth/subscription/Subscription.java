package com.gameflix.auth.subscription;

import jakarta.persistence.*;

@Entity
@Table(name = "subscriptions")
public class Subscription {
    public enum Plan { BASIC, PREMIUM }

    @Id
    @Column(name = "user_id")
    private Long userId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Plan plan;

    protected Subscription() {}
    public Subscription(Long userId, Plan plan) {
        this.userId = userId;
        this.plan = plan;
    }
    public Plan getPlan() { return plan; }
}
