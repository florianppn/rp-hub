package com.rphub.api.service;

import com.rphub.api.dto.request.DepositRequest;
import com.rphub.api.dto.request.PaymentRequest;
import com.rphub.api.dto.request.WithdrawalRequest;
import com.rphub.api.dto.response.TransactionResponse;
import com.rphub.api.entity.Account;
import com.rphub.api.entity.Transaction;
import com.rphub.api.exception.ResourceNotFoundException;
import com.rphub.api.mapper.TransactionMapper;
import com.rphub.api.repository.AccountRepository;
import com.rphub.api.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository bankAccountRepository;
    private final TransactionMapper transactionMapper;

    public TransactionService(
        TransactionRepository transactionRepository,
        AccountRepository bankAccountRepository,
        TransactionMapper transactionMapper
    ) {
        this.transactionRepository = transactionRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable).map(transactionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(UUID publicId) {
        Transaction tx = transactionRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction non trouvé avec l'ID : " + publicId));
        return transactionMapper.toResponse(tx);
    }

    public TransactionResponse payment(PaymentRequest request) {
        Account source = loadAccount(request.accountNumberSource());
        Account target = loadAccount(request.accountNumberTarget());
        source.debit(request.amount());
        target.credit(request.amount());
        Transaction tx = Transaction.payment(source, target, request.amount(), request.category());
        return transactionMapper.toResponse(transactionRepository.save(tx));
    }

    public TransactionResponse withdraw(WithdrawalRequest request) {
        Account source = loadAccount(request.accountNumberSource());
        source.debit(request.amount());
        Transaction tx = Transaction.withdrawal(source, request.amount(), request.category());
        return transactionMapper.toResponse(transactionRepository.save(tx));
    }

    public TransactionResponse deposit(DepositRequest request) {
        Account target = loadAccount(request.accountNumberTarget());
        target.credit(request.amount());
        Transaction tx = Transaction.deposit(target, request.amount(), request.category());
        return transactionMapper.toResponse(transactionRepository.save(tx));
    }

    private Account loadAccount(String accountNumber) {
        return bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Compte bancaire non trouvé avec le numéro : " + accountNumber)
                );
    }

}
