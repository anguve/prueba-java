package com.btg.pactual.funds.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.pactual.funds.domain.Fund;

public interface FundRepository extends MongoRepository<Fund, String> {

    Optional<Fund> findByFundNumber(int fundNumber);
}
