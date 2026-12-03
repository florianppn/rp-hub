package com.rphub.api.mapper;

import com.rphub.api.dto.response.AccountResponse;
import com.rphub.api.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account bankAccount) {
        return new AccountResponse(
                bankAccount.getAccountNumber(),
                bankAccount.getBalance(),
                bankAccount.getStatus(),
                bankAccount.getTypeAccount()
        );
    }

}
