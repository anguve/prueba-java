package com.btg.pactual.funds.web.dto;

import java.time.Instant;

import com.btg.pactual.funds.domain.SubscriptionStatus;

public record SubscriptionResponse(
        String id, int fundNumber, String fundName, long amountCop, SubscriptionStatus status, Instant createdAt) {}
