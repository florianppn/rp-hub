package com.rphub.api.controller;

import com.rphub.api.dto.request.CreateAccountRequest;
import com.rphub.api.dto.response.AccountResponse;
import com.rphub.api.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService bankAccountService) {
        this.accountService = bankAccountService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AccountResponse> getBankAccounts(Pageable pageable) {
        return accountService.getAccounts(pageable);
    }

    @GetMapping("/{publicId}")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse getBankAccount(
        @PathVariable UUID publicId
    ) {
        return accountService.getAccount(publicId);
    }

    @GetMapping("/me")
    public AccountResponse getMyBankAccount(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return accountService.getAccount(UUID.fromString(jwt.getSubject()));
    }

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createBankAccount(
        @Valid @RequestBody CreateAccountRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return accountService.createAccount(UUID.fromString(jwt.getSubject()), request);
    }

    @PatchMapping("/{accountNumber}/freeze")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse freezeAccount(
        @PathVariable String accountNumber
    ) {
        return accountService.freezeAccount(accountNumber);
    }

    @PatchMapping("/{accountNumber}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse activateAccount(
            @PathVariable String accountNumber
    ) {
        return accountService.activateAccount(accountNumber);
    }

}
