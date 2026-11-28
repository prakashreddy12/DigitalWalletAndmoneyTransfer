package com.jpa.DigitalWalletAndmoneyTransfer;

import com.jpa.DigitalWalletAndmoneyTransfer.entity.Account;
import com.jpa.DigitalWalletAndmoneyTransfer.repository.AccountRepository;
import com.jpa.DigitalWalletAndmoneyTransfer.service.WalletService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
class DigitalWalletAndmoneyTransferApplicationTests {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private WalletService walletService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void contextLoads() {}

    @Test
    @Transactional
    void walksEntityLifecycleAndDemonstratesPersistenceContextBehavior() {
        Account account = new Account("Lifecycle");
        System.out.println("[state] transient id=" + account.getId() + ", contains=" + em.contains(account));

        em.persist(account);
        System.out.println("[state] managed id=" + account.getId() + ", contains=" + em.contains(account));

        account.setOwner("Lifecycle Changed");
        em.flush();
        System.out.println("[state] flushed/managed id=" + account.getId() + ", auditing=" +
                account.getCreatedBy() + "/" + account.getCreatedDate());

        em.detach(account);
        System.out.println("[state] detached contains=" + em.contains(account));

        account.setOwner("Outside Transaction");
        assertThat(em.contains(account)).isFalse();
        Account merged = em.merge(account);
        System.out.println("[state] merged back to managed id=" + merged.getId() +
                ", contains=" + em.contains(merged));

        em.remove(merged);
        em.flush();
        System.out.println("[state] removed contains=" + em.contains(merged));

        assertThat(account.getCreatedDate()).isNotNull();
        assertThat(account.getLastModifiedDate()).isNotNull();
        assertThat(account.getCreatedBy()).isEqualTo("learning-test");
    }

    @Test
    @Transactional
    void dirtyCheckingAndFirstLevelCache() {
        Account account = new Account("Cache");
        account.setBalance(new BigDecimal("100.00"));
        em.persist(account);
        em.flush();

        account.setOwner("Dirty checked on commit");

        Account first = em.find(Account.class, account.getId());
        Account second = em.find(Account.class, account.getId());
        assertSame(first, second);
    }

    @Test
    @Transactional
    void flushModesDifferForJpqlAutoFlush() {
        Account account = new Account("Flush");
        account.setBalance(new BigDecimal("100.00"));
        em.persist(account);
        em.flush();

        account.setBalance(new BigDecimal("777.00"));
        em.setFlushMode(FlushModeType.AUTO);
        em.createQuery("select a from Account a where a.id = :id", Account.class)
                .setParameter("id", account.getId())
                .getSingleResult();
        Number autoStored = (Number) em.createNativeQuery(
                        "select balance from accounts where id = " + account.getId())
                .getSingleResult();
        assertThat(new BigDecimal(autoStored.toString())).isEqualByComparingTo(new BigDecimal("777"));

        em.setFlushMode(FlushModeType.COMMIT);
        account.setBalance(new BigDecimal("888.00"));
        em.createQuery("select a from Account a where a.id = :id", Account.class)
                .setParameter("id", account.getId())
                .getSingleResult();
        Number commitStored = (Number) em.createNativeQuery(
                        "select balance from accounts where id = " + account.getId())
                .getSingleResult();
        assertThat(new BigDecimal(commitStored.toString())).isEqualByComparingTo(new BigDecimal("777"));
    }

    @Test
    @Transactional
    void generatedIdEqualsAndHashCodeChangesTransientToManagedState() {
        Account transientAccount = new Account("Hash");
        Set<Account> set = new HashSet<>();
        int transientHash = transientAccount.hashCode();
        set.add(transientAccount);

        em.persist(transientAccount);
        em.flush();
        int managedHash = transientAccount.hashCode();

        System.out.println("[equals/hashCode] transient hash=" + transientHash +
                ", managed hash=" + managedHash + ", set lookup=" + set.contains(transientAccount));
        assertThat(managedHash).isNotEqualTo(transientHash);
        assertThat(set.contains(transientAccount)).isFalse();
    }

    @Test
    void reproducesLostUpdateWith50Threads() throws Exception {
        Account account = walletServiceAccount("No lock");
        AtomicInteger concurrencyFailures = new AtomicInteger();
        runDeposits(50, () -> {
            try {
                walletService.depositNoLock(account.getId(), BigDecimal.TEN);
            } catch (org.springframework.orm.ObjectOptimisticLockingFailureException ex) {
                concurrencyFailures.incrementAndGet();
            }
        });

        BigDecimal balance = getBalance(account.getId());
        System.out.println("[no-lock] 50 deposits: final balance=" + balance +
                " (correct=" + new BigDecimal("500.00") +
                ", concurrency failures=" + concurrencyFailures + ")");
        assertThat(balance).isNotEqualByComparingTo(new BigDecimal("500.00"));
    }

    @Test
    void optimisticLockingWithRetryAlwaysDeposits500() throws Exception {
        Account account = walletServiceAccount("Optimistic");
        AtomicInteger retries = new AtomicInteger();

        runDeposits(50, () -> {
            int attempts = 0;
            while (true) {
                try {
                    walletService.depositOptimisticOnce(account.getId(), BigDecimal.TEN);
                    if (attempts > 0) retries.addAndGet(attempts);
                    return;
                } catch (org.springframework.orm.ObjectOptimisticLockingFailureException ex) {
                    attempts++;
                    if (attempts >= 100) throw ex;
                }
            }
        });

        BigDecimal balance = getBalance(account.getId());
        System.out.println("[optimistic] final balance=" + balance + ", retry count=" + retries);
        assertThat(balance).isEqualByComparingTo(new BigDecimal("500.00"));
    }

    @Test
    void pessimisticLockingAlwaysDeposits500() throws Exception {
        Account account = walletServiceAccount("Pessimistic");
        runDeposits(50, () -> walletService.depositPessimistic(account.getId(), BigDecimal.TEN));

        BigDecimal balance = getBalance(account.getId());
        assertThat(balance).isEqualByComparingTo(new BigDecimal("500.00"));
        System.out.println("[pessimistic] final balance=" + balance);
    }

    @Test
    void ascendingIdLockOrderPreventsTransferDeadlocks() {
        Account a = walletServiceAccount("A");
        Account b = walletServiceAccount("B");

        walletService.transferLockedInIdOrder(a.getId(), b.getId(), new BigDecimal("25"));
        walletService.transferLockedInIdOrder(b.getId(), a.getId(), new BigDecimal("25"));

        assertThat(getBalance(a.getId())).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(getBalance(b.getId())).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void recordsLowAndHighContentionComparison() throws Exception {
        System.out.println("| Approach | Contention | Threads | Throughput | Retries | Failures |");
        System.out.println("|---|---|---:|---:|---:|---:|");
        runComparisonRow("no-lock", 10);
        runComparisonRow("no-lock", 50);
        runComparisonRow("optimistic", 10);
        runComparisonRow("optimistic", 50);
        runComparisonRow("pessimistic", 10);
        runComparisonRow("pessimistic", 50);
    }

    private void runComparisonRow(String approach, int threads) throws Exception {
        Account account = walletServiceAccount("Comparison-" + approach + "-" + threads);
        AtomicInteger retries = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();
        Instant start = Instant.now();

        runDeposits(threads, () -> {
            if ("no-lock".equals(approach)) {
                try {
                    walletService.depositNoLock(account.getId(), BigDecimal.ONE);
                } catch (org.springframework.orm.ObjectOptimisticLockingFailureException ex) {
                    failures.incrementAndGet();
                }
            } else if ("optimistic".equals(approach)) {
                int attempts = 0;
                while (true) {
                    try {
                        walletService.depositOptimisticOnce(account.getId(), BigDecimal.ONE);
                        retries.addAndGet(attempts);
                        return;
                    } catch (org.springframework.orm.ObjectOptimisticLockingFailureException ex) {
                        attempts++;
                        if (attempts >= 100) {
                            failures.incrementAndGet();
                            return;
                        }
                    }
                }
            } else {
                walletService.depositPessimistic(account.getId(), BigDecimal.ONE);
            }
        });

        long elapsedMillis = Duration.between(start, Instant.now()).toMillis();
        double throughput = elapsedMillis == 0 ? threads : threads * 1000.0 / elapsedMillis;
        String contention = threads == 10 ? "low" : "high";
        System.out.printf("| %s | %s | %d | %.1f tx/s | %d | %d |%n",
                approach, contention, threads, throughput, retries.get(), failures.get());
    }

    private Account walletServiceAccount(String owner) {
        Account account = new Account(owner);
        return accountRepository.saveAndFlush(account);
    }

    private BigDecimal getBalance(Long id) {
        return accountRepository.findById(id).orElseThrow().getBalance();
    }

    private void runDeposits(int count, Runnable deposit) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(25);
        CountDownLatch ready = new CountDownLatch(count);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(count);
        java.util.List<Future<?>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < count; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                try {
                    deposit.run();
                } finally {
                    done.countDown();
                }
            }));
        }
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        assertThat(done.await(30, TimeUnit.SECONDS)).isTrue();
        for (Future<?> future : futures) future.get(10, TimeUnit.SECONDS);
        pool.shutdownNow();
    }
}
