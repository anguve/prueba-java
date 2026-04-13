package com.btg.pactual.funds.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "funds")
public class Fund {

    @Id
    private String id;

    private int fundNumber;

    private String name;

    private long minimumAmountCop;

    private String category;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getFundNumber() {
        return fundNumber;
    }

    public void setFundNumber(int fundNumber) {
        this.fundNumber = fundNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getMinimumAmountCop() {
        return minimumAmountCop;
    }

    public void setMinimumAmountCop(long minimumAmountCop) {
        this.minimumAmountCop = minimumAmountCop;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
