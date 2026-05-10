package com.example.springBootPractice.config;

import com.example.springBootPractice.entity.Account;
import com.example.springBootPractice.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initialize sample data on application startup
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Create sample accounts
        Account account1 = new Account("ACC001", 1000.0, "John Doe");
        Account account2 = new Account("ACC002", 500.0, "Jane Smith");
        Account account3 = new Account("ACC003", 2000.0, "Bob Johnson");
        
        accountRepository.save(account1);
        accountRepository.save(account2);
        accountRepository.save(account3);
        
        System.out.println("✅ Sample accounts created successfully!");
        System.out.println("   - ACC001: $1000 (John Doe)");
        System.out.println("   - ACC002: $500 (Jane Smith)");
        System.out.println("   - ACC003: $2000 (Bob Johnson)");
        System.out.println("\n📡 API Endpoints Ready:");
        System.out.println("   - Transfer: http://localhost:8080/api/transactions/transfer?from=ACC001&to=ACC002&amount=100");
        System.out.println("   - Get Account: http://localhost:8080/api/transactions/account/ACC001");
        System.out.println("   - Total Balance: http://localhost:8080/api/transactions/total-balance");
    }
}
