package com.rphub.api.entity;

import com.rphub.api.enums.StatusAccount;
import com.rphub.api.enums.TypeAccount;
import com.rphub.api.exception.BankingException;
import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "character_id", nullable = false, updatable = false)
    private Character character;

    @Version
    @Column(insertable=false, nullable=false)
    private Long version;

    @Column(name="account_number", unique = true, nullable = false, length = 30, updatable = false)
    private String accountNumber;

    @Column(name = "account_balance", nullable = false, precision = 15, scale = 2, insertable = false)
    @Generated(event = EventType.INSERT)
    private BigDecimal accountBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15, insertable = false)
    @Generated(event = EventType.INSERT)
    private StatusAccount status;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_account", nullable = false, length = 15, updatable = false)
    private TypeAccount typeAccount;

    protected Account() {} // pour Hybernate

    public Account(
            Character character,
            String accountNumber,
            TypeAccount typeAccount
    ) {
        this.character = character;
        this.accountNumber = accountNumber;
        this.typeAccount = typeAccount;
    }

    public Account(Character character, String accountNumber, BigDecimal accountBalance) {
        this.character = character;
        this.accountNumber = accountNumber;
        this.accountBalance = accountBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Character getCharacter() {
        return character;
    }

    public BigDecimal getBalance() {
        return accountBalance;
    }

    public StatusAccount getStatus() {
        return status;
    }

    public TypeAccount getTypeAccount() { return typeAccount; }

    public void debit(BigDecimal amount) {
        if(accountBalance.compareTo(amount) < 0) {
            throw new BankingException("solde insuffisant.");
        } else if (status.equals(StatusAccount.ACTIVE)) {
            throw new BankingException("interdiction de débiter le compte.");
        } else {
            accountBalance = accountBalance.subtract(amount);
        }
    }

    public void credit(BigDecimal amount) {
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("montant invalide");
        } else if (status.equals(StatusAccount.ACTIVE)) {
            throw new BankingException("interdiction de créditer le compte.");
        } else {
            accountBalance = accountBalance.add(amount);
        }
    }

    public void freeze() {
        if(status.equals(StatusAccount.CLOSED)) {
            throw new BankingException("Impossible, le compte est clôturé.");
        }
        this.status = StatusAccount.FROZEN;
    }

    public void close() {
        if(accountBalance.signum() != 0) {
            throw new BankingException("Impossible, le compte n'est pas vide.");
        } else if (status.equals(StatusAccount.CLOSED)) {
            throw new BankingException("Impossible, le compte est déjà clôturé.");
        }
        this.status = StatusAccount.CLOSED;
    }

    public void activate() {
        if(status.equals(StatusAccount.CLOSED)) {
            throw new BankingException("Impossible, le compte est clôturé.");
        }
        this.status = StatusAccount.ACTIVE;
    }

}