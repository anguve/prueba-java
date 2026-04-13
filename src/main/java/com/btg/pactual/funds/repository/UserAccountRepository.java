package com.btg.pactual.funds.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.btg.pactual.funds.domain.UserAccount;

public interface UserAccountRepository extends MongoRepository<UserAccount, String> {

    Optional<UserAccount> findByEmail(String email);

    boolean existsByEmail(String email);
}
