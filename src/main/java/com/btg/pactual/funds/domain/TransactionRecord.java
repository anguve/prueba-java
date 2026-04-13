package com.btg.pactual.funds.domain;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "transactions")
public class TransactionRecord {

    @Id
    private String id;

    @Indexed
    private String userId;

    private TransactionType type;

    private int fundNumber;

    private String fundName;

    private long amountCop;

    private long balanceAfterCop;

    private Instant createdAt;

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

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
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

    public long getBalanceAfterCop() {
        return balanceAfterCop;
    }

    public void setBalanceAfterCop(long balanceAfterCop) {
        this.balanceAfterCop = balanceAfterCop;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
