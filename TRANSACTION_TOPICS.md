# Spring Boot Transaction Management - Complete Guide

## Overview
This document covers all major topics related to Spring Boot transaction management.

---

## TOPIC 1: @Transactional Annotation

### Basic Usage
```java
@Transactional
public void transferMoney(String from, String to, Double amount) {
    // All DB operations are transactional
    // Automatically commits on success, rolls back on exception
}
```

### Key Features
- Automatic transaction management
- Commits on method completion
- Rolls back on RuntimeException
- Can be applied at class or method level

---

## TOPIC 2: Propagation Levels

Defines how transactions interact with existing transactions.

### 2.1 REQUIRED (Default)
```java
@Transactional(propagation = Propagation.REQUIRED)
public void method() {
    // Reuses existing transaction if present
    // Creates new transaction if none exists
}
```
**Use Case**: Most common, for business operations

### 2.2 REQUIRES_NEW
```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void method() {
    // Always creates NEW transaction
    // Suspends existing transaction
}
```
**Use Case**: Independent operations (e.g., logging, audit)

### 2.3 NESTED
```java
@Transactional(propagation = Propagation.NESTED)
public void method() {
    // Creates savepoint in existing transaction
    // Can rollback independently
}
```
**Use Case**: Partial rollback scenarios

### 2.4 SUPPORTS
```java
@Transactional(propagation = Propagation.SUPPORTS)
public void method() {
    // Uses transaction if available
    // Continues non-transactionally if not
}
```
**Use Case**: Read operations that may be called from transactional context

### 2.5 MANDATORY
```java
@Transactional(propagation = Propagation.MANDATORY)
public void method() {
    // REQUIRES existing transaction
    // Throws exception if none exists
}
```
**Use Case**: Methods that MUST run in transaction

### 2.6 NOT_SUPPORTED
```java
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public void method() {
    // Executes NON-transactionally
    // Suspends any existing transaction
}
```
**Use Case**: Non-critical logging, metrics

### 2.7 NEVER
```java
@Transactional(propagation = Propagation.NEVER)
public void method() {
    // Executes NON-transactionally
    // Throws exception if transaction exists
}
```
**Use Case**: Strictly non-transactional operations

---

## TOPIC 3: Isolation Levels

Defines data visibility and concurrency control.

### Problems Prevented
| Isolation Level | Dirty Read | Non-Rep. Read | Phantom Read |
|---|---|---|---|
| READ_UNCOMMITTED | ❌ | ❌ | ❌ |
| READ_COMMITTED | ✅ | ❌ | ❌ |
| REPEATABLE_READ | ✅ | ✅ | ❌ |
| SERIALIZABLE | ✅ | ✅ | ✅ |

### 3.1 READ_UNCOMMITTED (Lowest)
```java
@Transactional(isolation = Isolation.READ_UNCOMMITTED)
public void method() {
    // Reads uncommitted data
    // Highest performance, lowest safety
}
```

### 3.2 READ_COMMITTED (Default for most DBs)
```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public void method() {
    // Reads only committed data
    // Prevents dirty reads
}
```

### 3.3 REPEATABLE_READ
```java
@Transactional(isolation = Isolation.REPEATABLE_READ)
public void method() {
    // Same data read multiple times = same result
    // Prevents dirty reads and non-repeatable reads
}
```

### 3.4 SERIALIZABLE (Highest)
```java
@Transactional(isolation = Isolation.SERIALIZABLE)
public void method() {
    // Transactions execute sequentially
    // Prevents all anomalies
    // Lowest performance
}
```

---

## TOPIC 4: Rollback Rules

Defines when transactions should rollback.

### 4.1 Default Behavior
```java
@Transactional
public void method() {
    // Rolls back on: RuntimeException and subclasses
    // Does NOT rollback on: Checked Exceptions
}
```

### 4.2 Rollback on All Exceptions
```java
@Transactional(rollbackFor = Exception.class)
public void method() throws Exception {
    // Rolls back on ANY exception
    // Includes checked exceptions
}
```

### 4.3 Rollback on Specific Exceptions
```java
@Transactional(rollbackFor = {SQLException.class, IOException.class})
public void method() throws Exception {
    // Only specified exceptions trigger rollback
}
```

### 4.4 No Rollback for Specific Exceptions
```java
@Transactional(noRollbackFor = ValidationException.class)
public void method() {
    // Specified exceptions do NOT trigger rollback
    // Useful for expected exceptions
}
```

---

## TOPIC 5: Read-Only Transactions

Optimizes performance for read operations.

### Basic Usage
```java
@Transactional(readOnly = true)
public Account getAccount(Long id) {
    return accountRepository.findById(id).orElse(null);
}
```

### Benefits
- Database can optimize for reads
- Prevents accidental modifications
- Better performance for read-heavy operations
- Flush mode set to NEVER (except for @Modifying queries)

### Example with Multiple Reads
```java
@Transactional(readOnly = true)
public AccountSummary getSummary(String accountNumber) {
    Account account = accountRepository.findByAccountNumber(accountNumber);
    List<Transaction> transactions = transactionRepository.findByAccount(account);
    // Multiple reads, zero writes
    return new AccountSummary(account, transactions);
}
```

---

## TOPIC 6: Transaction Timeout

Sets maximum duration for transaction execution.

### Usage
```java
@Transactional(timeout = 30) // 30 seconds
public void longRunningOperation() {
    // If takes > 30 seconds, throws TransactionTimedOutException
}
```

### Practical Example
```java
@Transactional(timeout = 10)
public void transferMoney(String from, String to, Double amount) {
    Account sender = accountRepository.findByAccountNumber(from);
    Account receiver = accountRepository.findByAccountNumber(to);
    
    sender.setBalance(sender.getBalance() - amount);
    receiver.setBalance(receiver.getBalance() + amount);
    
    accountRepository.save(sender);
    accountRepository.save(receiver);
    
    // Must complete within 10 seconds
}
```

### Default
- If not specified: uses database/container default (usually unlimited)
- In seconds (not milliseconds)

---

## TOPIC 7: Combining Multiple Attributes

```java
@Transactional(
    propagation = Propagation.REQUIRED,
    isolation = Isolation.READ_COMMITTED,
    timeout = 30,
    readOnly = false,
    rollbackFor = Exception.class
)
public void complexBusinessLogic() throws Exception {
    // Complex transaction with all configurations
}
```

---

## TOPIC 8: Programmatic Transaction Management

Manual control using `TransactionTemplate` or `PlatformTransactionManager`.

### 8.1 Using PlatformTransactionManager
```java
@Autowired
private PlatformTransactionManager transactionManager;

public void manualTransfer(String from, String to, Double amount) {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    def.setName("manual-transfer");
    def.setPropagationBehavior(DefaultTransactionDefinition.PROPAGATION_REQUIRED);
    def.setIsolationLevel(DefaultTransactionDefinition.ISOLATION_READ_COMMITTED);
    def.setTimeout(30);
    
    TransactionStatus status = transactionManager.getTransaction(def);
    try {
        // Perform operations
        performTransfer(from, to, amount);
        transactionManager.commit(status);
    } catch (Exception e) {
        transactionManager.rollback(status);
        throw e;
    }
}
```

### 8.2 Partial Rollback with Savepoint
```java
public void partialRollback() {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    TransactionStatus status = transactionManager.getTransaction(def);
    
    try {
        // Operation 1 - will commit
        operation1();
        
        // Create savepoint
        Object savepoint = status.createSavepoint();
        
        try {
            // Operation 2 - might rollback
            operation2();
        } catch (Exception e) {
            // Rollback only to savepoint
            status.rollbackToSavepoint(savepoint);
        }
        
        transactionManager.commit(status);
    } catch (Exception e) {
        transactionManager.rollback(status);
        throw e;
    }
}
```

### 8.3 Using TransactionTemplate (Cleaner)
```java
@Autowired
private TransactionTemplate transactionTemplate;

public void transfer(String from, String to, Double amount) {
    transactionTemplate.execute(status -> {
        try {
            performTransfer(from, to, amount);
            return null; // Auto-commits on success
        } catch (Exception e) {
            status.setRollbackOnly(); // Manual rollback
            throw e;
        }
    });
}
```

---

## TOPIC 9: Class-Level vs Method-Level

### Class-Level (Applies to all methods)
```java
@Service
@Transactional
public class UserService {
    public void create(User user) { } // Transactional
    public void update(User user) { } // Transactional
    public User find(Long id) { }     // Transactional
}
```

### Method-Level (Overrides class-level)
```java
@Service
@Transactional
public class UserService {
    public void create(User user) { }           // Uses class-level
    
    @Transactional(readOnly = true)
    public User find(Long id) { }               // Overrides: read-only
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String message) { }         // Overrides: new transaction
}
```

---

## TOPIC 10: Best Practices

### ✅ DO

1. **Keep transactions short**
   ```java
   @Transactional
   public void transferMoney(String from, String to, Double amount) {
       // Only DB operations
       // No long-running tasks
   }
   ```

2. **Use @Transactional at service layer**
   ```java
   @Service
   public class AccountService {
       @Transactional
       public void transfer(...) { }
   }
   ```

3. **Use readOnly for queries**
   ```java
   @Transactional(readOnly = true)
   public List<Account> getAllAccounts() {
       return accountRepository.findAll();
   }
   ```

4. **Specify rollbackFor for checked exceptions if needed**
   ```java
   @Transactional(rollbackFor = SQLException.class)
   public void insert(...) throws SQLException { }
   ```

5. **Set appropriate timeout**
   ```java
   @Transactional(timeout = 60)
   public void bulkOperation() { }
   ```

### ❌ DON'T

1. **Don't call external APIs inside @Transactional**
   ```java
   // ❌ BAD
   @Transactional
   public void process() {
       paymentService.charge(); // Network call inside transaction
   }
   
   // ✅ GOOD
   paymentService.charge(); // Outside transaction
   @Transactional
   public void updateDatabase() { }
   ```

2. **Don't use default rollback for checked exceptions**
   ```java
   // ❌ BAD - Checked exception won't rollback
   @Transactional
   public void operation() throws IOException { }
   
   // ✅ GOOD
   @Transactional(rollbackFor = IOException.class)
   public void operation() throws IOException { }
   ```

3. **Don't mix propagation levels carelessly**
   ```java
   // Use REQUIRES_NEW only when needed
   @Transactional(propagation = Propagation.REQUIRES_NEW)
   public void operation() { }
   ```

---

## TOPIC 11: Common Scenarios

### Scenario 1: Money Transfer
```java
@Transactional
public void transferMoney(String from, String to, Double amount) {
    Account sender = accountRepository.findByAccountNumber(from);
    Account receiver = accountRepository.findByAccountNumber(to);
    
    if (sender.getBalance() < amount) {
        throw new InsufficientFundsException();
    }
    
    sender.setBalance(sender.getBalance() - amount);
    receiver.setBalance(receiver.getBalance() + amount);
    
    accountRepository.save(sender);
    accountRepository.save(receiver);
    // Either both succeed or both fail
}
```

### Scenario 2: Audit Logging (Independent Transaction)
```java
@Transactional
public void criticalOperation() {
    // Main operation
    performCriticalWork();
    
    // Log independently - even if main fails
    logAuditTrail();
}

@Transactional(propagation = Propagation.REQUIRES_NEW)
private void logAuditTrail() {
    // Separate transaction - commits even if main fails
}
```

### Scenario 3: Batch Processing with Partial Success
```java
@Transactional
public void processBatch(List<Order> orders) {
    for (Order order : orders) {
        try {
            processOrder(order);
        } catch (InvalidOrderException e) {
            // Log but continue - allows partial success
        }
    }
}
```

---

## Summary Table

| Feature | Usage | Example |
|---------|-------|---------|
| **Propagation** | How to handle nested transactions | `propagation = REQUIRES_NEW` |
| **Isolation** | Data visibility control | `isolation = READ_COMMITTED` |
| **Timeout** | Max transaction duration | `timeout = 30` |
| **ReadOnly** | Optimize for reads | `readOnly = true` |
| **RollbackFor** | Specify rollback triggers | `rollbackFor = Exception.class` |
| **NoRollbackFor** | Exclude from rollback | `noRollbackFor = ValidationException.class` |

---

## Testing Transactions

```java
@Test
@Transactional
public void testTransfer() {
    transactionService.transferMoney("ACC001", "ACC002", 100);
    
    Account sender = accountRepository.findByAccountNumber("ACC001");
    Account receiver = accountRepository.findByAccountNumber("ACC002");
    
    assertEquals(900, sender.getBalance());
    assertEquals(1100, receiver.getBalance());
    // Auto-rollback after test
}
```

---

## Key Takeaways

1. **@Transactional** automates transaction management
2. **Propagation** controls transaction nesting behavior
3. **Isolation Levels** balance consistency with performance
4. **Rollback Rules** define exception handling
5. **ReadOnly** optimizes read operations
6. **Programmatic management** provides fine-grained control
7. **Keep transactions short** and focused on DB operations
