package com.jpa.DigitalWalletAndmoneyTransfer.service;

import com.jpa.DigitalWalletAndmoneyTransfer.entity.Account;
import com.jpa.DigitalWalletAndmoneyTransfer.entity.LedgerTransaction;
import com.jpa.DigitalWalletAndmoneyTransfer.repository.AccountRepository;
import com.jpa.DigitalWalletAndmoneyTransfer.repository.LedgerTransactionRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {
    private final AccountRepository accounts;
    private final LedgerTransactionRepository transactions;

    public WalletService(AccountRepository accounts, LedgerTransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    @Transactional
    public void depositNoLock(Long accountId, BigDecimal amount) {
        Account account = accounts.findById(accountId).orElseThrow();
        account.deposit(amount);
    }

    @Transactional
    public void depositOptimisticOnce(Long accountId, BigDecimal amount) {
        Account account = accounts.findById(accountId).orElseThrow();
        account.deposit(amount);
    }

    public void depositOptimisticWithRetry(Long accountId, BigDecimal amount, int maxAttempts) {
        int attempts = 0;
        while (true) {
            attempts++;
            try {
                depositOptimisticOnce(accountId, amount);
                return;
            } catch (ObjectOptimisticLockingFailureException ex) {
                if (attempts >= maxAttempts) {
                    throw ex;
                }
            }
        }
    }

    @Transactional
    public void depositPessimistic(Long accountId, BigDecimal amount) {
        Account account = accounts.findByIdForUpdate(accountId).orElseThrow();
        account.deposit(amount);
    }

    @Transactional
    public void transferLockedInIdOrder(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) return;
        long firstId = Math.min(fromId, toId);
        long secondId = Math.max(fromId, toId);

        Account first = accounts.findByIdForUpdate(firstId).orElseThrow();
        Account second = accounts.findByIdForUpdate(secondId).orElseThrow();
        Account from = fromId.equals(firstId) ? first : second;
        Account to = toId.equals(firstId) ? first : second;

        from.withdraw(amount);
        to.deposit(amount);
        transactions.save(new LedgerTransaction(fromId, toId, amount));
    }
}
