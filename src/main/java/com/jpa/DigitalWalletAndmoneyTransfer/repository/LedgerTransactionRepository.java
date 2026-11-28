package com.jpa.DigitalWalletAndmoneyTransfer.repository;

import com.jpa.DigitalWalletAndmoneyTransfer.entity.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, Long> {}
