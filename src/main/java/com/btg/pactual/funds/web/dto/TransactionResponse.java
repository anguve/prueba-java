package com.btg.pactual.funds.web.dto;

import java.time.Instant;

import com.btg.pactual.funds.domain.TransactionType;

public record TransactionResponse(
        String id,
        TransactionType type,
        int fundNumber,
        String fundName,
        long amountCop,
        long balanceAfterCop,
        Instant createdAt) {}
