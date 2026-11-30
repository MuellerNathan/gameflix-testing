package com.gameflix.auth.subscription;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final SubscriptionService service;
    public SubscriptionController(SubscriptionService service) { this.service = service; }

    @GetMapping("/plans")
    public Subscription.Plan[] plans() { return Subscription.Plan.values(); }

    @GetMapping("/me")
    public SubscriptionService.Status current(@AuthenticationPrincipal Jwt jwt) {
        return service.current(Long.valueOf(jwt.getSubject()));
    }
    @PutMapping("/me")
    public SubscriptionService.Status select(@AuthenticationPrincipal Jwt jwt,
                                             @Valid @RequestBody PlanInput input) {
        return service.select(Long.valueOf(jwt.getSubject()), input.plan());
    }
    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal Jwt jwt) {
        service.cancel(Long.valueOf(jwt.getSubject()));
    }
    public record PlanInput(@NotNull Subscription.Plan plan) {}
}
