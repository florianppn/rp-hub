package com.rphub.api.repository;

import com.rphub.api.entity.Account;
import com.rphub.api.entity.Character;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByPublicId(UUID publicId);

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByCharacter(Character character);

}
