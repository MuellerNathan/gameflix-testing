package com.gameflix.auth.subscription;

import org.springframework.stereotype.Service;

@Service
public class SubscriptionService {
    private final SubscriptionRepository repository;
    public SubscriptionService(SubscriptionRepository repository) { this.repository = repository; }

    public Status current(Long userId) {
        return repository.findById(userId)
                .map(subscription -> new Status("ACTIVE", subscription.getPlan()))
                .orElse(new Status("NONE", null));
    }
    public Status select(Long userId, Subscription.Plan plan) {
        Subscription saved = repository.save(new Subscription(userId, plan));
        return new Status("ACTIVE", saved.getPlan());
    }
    public void cancel(Long userId) { repository.deleteById(userId); }
    public record Status(String status, Subscription.Plan plan) {}
}
