package com.rphub.api.controller;

import com.rphub.api.dto.request.DepositRequest;
import com.rphub.api.dto.request.PaymentRequest;
import com.rphub.api.dto.request.WithdrawalRequest;
import com.rphub.api.dto.response.TransactionResponse;
import com.rphub.api.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public Page<TransactionResponse> getTransactions(Pageable pageable) {
        return transactionService.getTransactions(pageable);
    }

    @GetMapping("/{publicId}")
    public TransactionResponse getTransaction(
        @PathVariable UUID publicId
    ) {
        return transactionService.getTransaction(publicId);
    }

    @PostMapping("/me/payment")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse payment(
        @Valid @RequestBody PaymentRequest request
    ) {
        return transactionService.payment(request);
    }

    @PostMapping("/me/withdrawal")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse withdraw(
        @Valid @RequestBody WithdrawalRequest request
    ) {
        return transactionService.withdraw(request);
    }

    @PostMapping("/me/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse deposit(
        @Valid @RequestBody DepositRequest request
    ) {
        return transactionService.deposit(request);
    }

}
