package com.rphub.api.service;

import com.rphub.api.dto.request.CreateAccountRequest;
import com.rphub.api.dto.response.AccountResponse;
import com.rphub.api.entity.Account;
import com.rphub.api.entity.Character;
import com.rphub.api.exception.ConflictException;
import com.rphub.api.exception.ResourceNotFoundException;
import com.rphub.api.mapper.AccountMapper;
import com.rphub.api.repository.AccountRepository;
import com.rphub.api.repository.CharacterRepository;
import com.rphub.api.service.generator.AccountNumberGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final CharacterRepository characterRepository;
    private final AccountMapper accountMapper;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountService(
        AccountRepository accountRepository,
        CharacterRepository characterRepository,
        AccountMapper accountMapper,
        AccountNumberGenerator accountNumberGenerator
    ) {
        this.accountRepository = accountRepository;
        this.characterRepository = characterRepository;
        this.accountMapper = accountMapper;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> getAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(accountMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID publicId) {
        Account bankAccount = accountRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Compte bancaire non trouvé avec l'ID : " + publicId));
        return accountMapper.toResponse(bankAccount);
    }

    public AccountResponse createAccount(UUID characterPublicId, CreateAccountRequest request) {
        Character character = characterRepository.findByPublicId(characterPublicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Personnage non trouvé avec l'ID : " + characterPublicId
                ));
        if(accountRepository.existsByCharacter(character)) {
            throw new ConflictException(
                    "Un compte bancaire est déjà associé à " +
                    character.getFirstName() + " " +
                    character.getLastName()
            );
        }
        String accountNumber = accountNumberGenerator.generate("NC");
        Account bankAccount = new Account(character, accountNumber, request.accountBalance());
        return accountMapper.toResponse(accountRepository.save(bankAccount));
    }

    public AccountResponse freezeAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Compte bancaire inexistant."));
        account.freeze();
        return accountMapper.toResponse(account);
    }

    public AccountResponse activateAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Compte bancaire inexistant."));
        account.activate();
        return accountMapper.toResponse(account);
    }

}
