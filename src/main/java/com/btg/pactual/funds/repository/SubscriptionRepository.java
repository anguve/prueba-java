package com.btg.pactual.funds.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.pactual.funds.domain.Subscription;
import com.btg.pactual.funds.domain.SubscriptionStatus;

public interface SubscriptionRepository extends MongoRepository<Subscription, String> {

    Optional<Subscription> findByUserIdAndFundNumberAndStatus(
            String userId, int fundNumber, SubscriptionStatus status);

    List<Subscription> findByUserIdAndStatusOrderByCreatedAtDesc(String userId, SubscriptionStatus status);
}
