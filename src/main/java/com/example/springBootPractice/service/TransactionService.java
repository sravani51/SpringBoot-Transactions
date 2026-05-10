package com.example.springBootPractice.service;

import com.example.springBootPractice.entity.Account;
import com.example.springBootPractice.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * Service class demonstrating Spring Boot Transaction Management
 * 
 * KEY TOPICS COVERED:
 * 1. @Transactional Annotation
 * 2. Propagation Levels
 * 3. Isolation Levels
 * 4. Rollback Rules
 * 5. Programmatic Transaction Management
 * 6. Transaction Timeout
 * 7. Read-Only Transactions
 */
@Service
public class TransactionService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private PlatformTransactionManager transactionManager;
    
    // ==================== TOPIC 1: BASIC @Transactional ====================
    
    /**
     * TOPIC 1: Basic @Transactional - Handles transaction automatically
     * Defaults: Propagation.REQUIRED, Isolation.DEFAULT, no timeout
     */
    @Transactional
    public void transferMoney(String fromAccount, String toAccount, Double amount) {
        Account sender = accountRepository.findByAccountNumber(fromAccount);
        Account receiver = accountRepository.findByAccountNumber(toAccount);
        
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);
        
        accountRepository.save(sender);
        accountRepository.save(receiver);
        // If any exception occurs, entire transaction rolls back
    }
    
    // ==================== TOPIC 2: Propagation Levels ====================
    
    /**
     * TOPIC 2a: REQUIRED (Default)
     * Reuses existing transaction if present, creates new if not
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public void transferWithRequired(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
    }
    
    /**
     * TOPIC 2b: REQUIRES_NEW
     * Always creates a new transaction, suspends existing one
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void transferWithRequiresNew(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
    }
    
    /**
     * TOPIC 2c: NESTED
     * Creates nested transaction (if supported by DB)
     */
    @Transactional(propagation = Propagation.NESTED)
    public void transferWithNested(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
    }
    
    /**
     * TOPIC 2d: SUPPORTS
     * Uses existing transaction if available, otherwise non-transactional
     */
    @Transactional(propagation = Propagation.SUPPORTS)
    public Account getAccountDetails(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }
    
    /**
     * TOPIC 2e: MANDATORY
     * Requires existing transaction, throws exception if none exists
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void mandatoryTransfer(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
    }
    
    /**
     * TOPIC 2f: NOT_SUPPORTED
     * Always executes non-transactionally, suspends existing transaction
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void logTransaction(String message) {
        // Logging without transaction context
        System.out.println("Log: " + message);
    }
    
    /**
     * TOPIC 2g: NEVER
     * Executes non-transactionally, throws exception if transaction exists
     */
    @Transactional(propagation = Propagation.NEVER)
    public void neverTransaction(String message) {
        System.out.println(message);
    }
    
    // ==================== TOPIC 3: Isolation Levels ====================
    
    /**
     * TOPIC 3a: DEFAULT Isolation
     * Uses database default isolation level
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.DEFAULT)
    public void transferWithDefault(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
    }
    
    /**
     * TOPIC 3b: READ_UNCOMMITTED
     * Allows reading uncommitted data (Dirty Reads)
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_UNCOMMITTED)
    public Double getBalanceReadUncommitted(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        return account.getBalance();
    }
    
    /**
     * TOPIC 3c: READ_COMMITTED
     * Only reads committed data (prevents Dirty Reads)
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public Double getBalanceReadCommitted(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        return account.getBalance();
    }
    
    /**
     * TOPIC 3d: REPEATABLE_READ
     * Prevents Dirty Reads and Non-Repeatable Reads
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Double getBalanceRepeatableRead(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        return account.getBalance();
    }
    
    /**
     * TOPIC 3e: SERIALIZABLE
     * Highest isolation - prevents all anomalies
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
    public Double getBalanceSerializable(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        return account.getBalance();
    }
    
    // ==================== TOPIC 4: Rollback Rules ====================
    
    /**
     * TOPIC 4a: Default Rollback - Only on RuntimeException
     */
    @Transactional
    public void transferWithDefaultRollback(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
        // RuntimeException will rollback
    }
    
    /**
     * TOPIC 4b: Rollback on Specific Exceptions
     */
    @Transactional(rollbackFor = Exception.class)
    public void transferWithCustomRollback(String fromAccount, String toAccount, Double amount) throws Exception {
        performTransfer(fromAccount, toAccount, amount);
        // All exceptions including checked exceptions will cause rollback
    }
    
    /**
     * TOPIC 4c: No Rollback for Specific Exceptions
     */
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public void transferNoRollbackForIllegalArg(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
        // IllegalArgumentException will NOT cause rollback
    }
    
    // ==================== TOPIC 5: Read-Only Transactions ====================
    
    /**
     * TOPIC 5: Read-Only Transaction
     * Optimizes for read operations, prevents accidental writes
     */
    @Transactional(readOnly = true)
    public Account getAccount(Long id) {
        return accountRepository.findById(id).orElse(null);
    }
    
    /**
     * TOPIC 5b: Read-Only with Query Optimization
     */
    @Transactional(readOnly = true)
    public Double getTotalBalance() {
        return accountRepository.findAll()
                .stream()
                .mapToDouble(Account::getBalance)
                .sum();
    }
    
    // ==================== TOPIC 6: Transaction Timeout ====================
    
    /**
     * TOPIC 6: Transaction Timeout (in seconds)
     * Transaction will fail if it takes longer than 10 seconds
     */
    @Transactional(timeout = 10)
    public void transferWithTimeout(String fromAccount, String toAccount, Double amount) {
        performTransfer(fromAccount, toAccount, amount);
        // Simulate long operation
        // If exceeds 10 seconds, transaction times out
    }
    
    // ==================== TOPIC 7: Combined Attributes ====================
    
    /**
     * TOPIC 7: Combined Transaction Configuration
     */
    @Transactional(
        propagation = Propagation.REQUIRED,
        isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED,
        timeout = 30,
        readOnly = false,
        rollbackFor = Exception.class
    )
    public void complexTransfer(String fromAccount, String toAccount, Double amount) throws Exception {
        performTransfer(fromAccount, toAccount, amount);
    }
    
    // ==================== TOPIC 8: Programmatic Transaction Management ====================
    
    /**
     * TOPIC 8: Programmatic Transaction Management
     * Manual control using TransactionTemplate or PlatformTransactionManager
     */
    public void programmaticTransfer(String fromAccount, String toAccount, Double amount) {
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setName("transfer-tx");
        def.setPropagationBehavior(DefaultTransactionDefinition.PROPAGATION_REQUIRED);
        def.setTimeout(30);
        
        TransactionStatus status = transactionManager.getTransaction(def);
        try {
            performTransfer(fromAccount, toAccount, amount);
            transactionManager.commit(status);
        } catch (Exception e) {
            transactionManager.rollback(status);
            throw new RuntimeException("Transfer failed", e);
        }
    }
    
    /**
     * TOPIC 8b: Manual Rollback
     */
    public void programmaticTransferManualRollback(String fromAccount, String toAccount, Double amount) {
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        TransactionStatus status = transactionManager.getTransaction(def);
        
        try {
            performTransfer(fromAccount, toAccount, amount);
            
            // Manual validation
            if (accountRepository.findByAccountNumber(toAccount).getBalance() < 0) {
                transactionManager.rollback(status);
                throw new IllegalStateException("Transfer resulted in negative balance");
            }
            
            transactionManager.commit(status);
        } catch (Exception e) {
            if (!status.isCompleted()) {
                transactionManager.rollback(status);
            }
            throw e;
        }
    }
    
    // ==================== HELPER METHOD ====================
    
    @Transactional(propagation = Propagation.MANDATORY)
    private void performTransfer(String fromAccount, String toAccount, Double amount) {
        Account sender = accountRepository.findByAccountNumber(fromAccount);
        Account receiver = accountRepository.findByAccountNumber(toAccount);
        
        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Invalid account");
        }
        
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);
        
        accountRepository.save(sender);
        accountRepository.save(receiver);
    }
}
