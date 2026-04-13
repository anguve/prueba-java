package com.btg.pactual.funds.domain;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "subscriptions")
@CompoundIndexes({
    @CompoundIndex(name = "user_fund_status", def = "{'userId': 1, 'fundNumber': 1, 'status': 1}")
})
public class Subscription {

    @Id
    private String id;

    private String userId;

    private int fundNumber;

    private String fundName;

    private long amountCop;

    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    private Instant createdAt;

    private Instant cancelledAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getFundNumber() {
        return fundNumber;
    }

    public void setFundNumber(int fundNumber) {
        this.fundNumber = fundNumber;
    }

    public String getFundName() {
        return fundName;
    }

    public void setFundName(String fundName) {
        this.fundName = fundName;
    }

    public long getAmountCop() {
        return amountCop;
    }

    public void setAmountCop(long amountCop) {
        this.amountCop = amountCop;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}
