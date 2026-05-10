# How to Run Spring Boot Transaction Application

## Prerequisites
- Java 17+ installed
- Maven installed (or use mvnw included in the project)
- Terminal/Command Prompt

---

## Step 1: Build the Project

### Option A: Using Maven (if installed)
```bash
mvn clean install
```

### Option B: Using Maven Wrapper (included in project)
```bash
mvnw.cmd clean install
```

---

## Step 2: Run the Application

### Option A: Using Maven
```bash
mvn spring-boot:run
```

### Option B: Using Maven Wrapper
```bash
mvnw.cmd spring-boot:run
```

### Option C: Run JAR file (after build)
```bash
java -jar target/springBootPractice-0.0.1-SNAPSHOT.jar
```

---

## Expected Output

When the application starts successfully, you should see:
```
✅ Sample accounts created successfully!
   - ACC001: $1000 (John Doe)
   - ACC002: $500 (Jane Smith)
   - ACC003: $2000 (Bob Johnson)

📡 API Endpoints Ready:
   - Transfer: http://localhost:8080/api/transactions/transfer?from=ACC001&to=ACC002&amount=100
   - Get Account: http://localhost:8080/api/transactions/account/ACC001
   - Total Balance: http://localhost:8080/api/transactions/total-balance
```

---

## Step 3: Test the Transactions

### Test 1: Simple Transfer
```
http://localhost:8080/api/transactions/transfer?from=ACC001&to=ACC002&amount=100
```
**Expected**: Transfer successful
- ACC001: $1000 → $900
- ACC002: $500 → $600

### Test 2: Get Account Details
```
http://localhost:8080/api/transactions/account/ACC001
```
**Expected**: Account object with updated balance

### Test 3: Get Total Balance
```
http://localhost:8080/api/transactions/total-balance
```
**Expected**: Sum of all account balances

### Test 4: Transfer with REQUIRES_NEW
```
http://localhost:8080/api/transactions/transfer-requires-new?from=ACC001&to=ACC002&amount=50
```
**Expected**: New transaction created independently

### Test 5: Transfer with Timeout
```
http://localhost:8080/api/transactions/transfer-timeout?from=ACC001&to=ACC002&amount=25
```
**Expected**: Transfer completes within 10-second timeout

### Test 6: Programmatic Transfer
```
http://localhost:8080/api/transactions/programmatic-transfer?from=ACC001&to=ACC002&amount=75
```
**Expected**: Transfer using manual transaction management

---

## Step 4: View H2 Database Console (Optional)

Navigate to:
```
http://localhost:8080/h2-console
```

Connection details:
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (leave empty)

Click "Connect" to view tables and data in real-time.

---

## Troubleshooting

### Problem: Port 8080 already in use
Change the port in `src/main/resources/application.properties`:
```properties
server.port=8081
```

### Problem: Java version error
Ensure Java 17 or higher is installed:
```bash
java -version
```

### Problem: Maven not found
Use the included Maven wrapper:
```bash
mvnw.cmd spring-boot:run
```

### Problem: H2 database not connecting
Verify `h2` dependency is added to `pom.xml` (should be auto-added)

---

## Quick Start Commands (Windows PowerShell)

```powershell
# 1. Build project
mvnw.cmd clean install

# 2. Run application
mvnw.cmd spring-boot:run

# 3. In another terminal, test an endpoint
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/transactions/transfer?from=ACC001&to=ACC002&amount=100"
$response.Content
```

---

## Code Structure

```
SpringBootPracticeApplication.java    ← Main entry point
│
├── entity/
│   └── Account.java                  ← Database entity
│
├── repository/
│   └── AccountRepository.java        ← Data access layer
│
├── service/
│   └── TransactionService.java       ← Business logic with @Transactional
│
├── controller/
│   └── TransactionController.java    ← REST endpoints
│
└── config/
    └── DataInitializer.java          ← Sample data initialization
```

---

## Key Files Modified

1. **pom.xml** - Added H2 database and fixed dependencies
2. **application.properties** - Added database configuration
3. **New files created** - Entity, Repository, Service, Controller, DataInitializer

---

## Testing Transaction Features

### Test Rollback on Exception
```bash
# Transfer more than balance (will fail)
http://localhost:8080/api/transactions/transfer?from=ACC002&to=ACC001&amount=10000
```
Response: "Transfer failed: Insufficient funds"

### Test Read-Only Transaction
The `getTotalBalance` endpoint uses `readOnly = true`:
```bash
http://localhost:8080/api/transactions/total-balance
```

### Test Propagation Levels
Try different endpoints to see propagation behavior:
- `/api/transactions/transfer` - Uses REQUIRED
- `/api/transactions/transfer-requires-new` - Uses REQUIRES_NEW

---

## Performance Tips

- First run takes longer (compiling and dependencies)
- Subsequent runs are faster
- H2 in-memory database resets on each restart
- Use `spring.jpa.show-sql=true` to debug queries (already enabled)

---

## Next Steps

1. Run the application
2. Test various endpoints
3. Check logs for transaction output
4. Review TRANSACTION_TOPICS.md for detailed explanations
5. Modify TransactionService.java to test different configurations
