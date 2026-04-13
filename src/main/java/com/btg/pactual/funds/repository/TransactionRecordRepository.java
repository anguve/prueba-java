package com.btg.pactual.funds.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.pactual.funds.domain.TransactionRecord;

public interface TransactionRecordRepository extends MongoRepository<TransactionRecord, String> {

    List<TransactionRecord> findByUserIdOrderByCreatedAtDesc(String userId);
}
