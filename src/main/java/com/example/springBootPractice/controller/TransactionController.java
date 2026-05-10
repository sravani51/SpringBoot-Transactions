package com.example.springBootPractice.controller;

import com.example.springBootPractice.entity.Account;
import com.example.springBootPractice.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for Transaction Operations
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    /**
     * Endpoint: Transfer money between accounts
     * GET: /api/transactions/transfer?from=ACC001&to=ACC002&amount=100
     */
    @GetMapping("/transfer")
    public ResponseEntity<String> transfer(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam Double amount) {
        try {
            transactionService.transferMoney(from, to, amount);
            return ResponseEntity.ok("Transfer successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Transfer failed: " + e.getMessage());
        }
    }
    
    /**
     * Endpoint: Transfer with REQUIRES_NEW propagation
     */
    @GetMapping("/transfer-requires-new")
    public ResponseEntity<String> transferRequiresNew(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam Double amount) {
        try {
            transactionService.transferWithRequiresNew(from, to, amount);
            return ResponseEntity.ok("Transfer (REQUIRES_NEW) successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Transfer failed: " + e.getMessage());
        }
    }
    
    /**
     * Endpoint: Get account details (read-only)
     */
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber) {
        Account account = transactionService.getAccountDetails(accountNumber);
        if (account != null) {
            return ResponseEntity.ok(account);
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Endpoint: Get total balance (read-only)
     */
    @GetMapping("/total-balance")
    public ResponseEntity<Double> getTotalBalance() {
        Double totalBalance = transactionService.getTotalBalance();
        return ResponseEntity.ok(totalBalance);
    }
    
    /**
     * Endpoint: Transfer with timeout
     */
    @GetMapping("/transfer-timeout")
    public ResponseEntity<String> transferWithTimeout(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam Double amount) {
        try {
            transactionService.transferWithTimeout(from, to, amount);
            return ResponseEntity.ok("Transfer (with timeout) successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Transfer failed: " + e.getMessage());
        }
    }
    
    /**
     * Endpoint: Programmatic transfer
     */
    @GetMapping("/programmatic-transfer")
    public ResponseEntity<String> programmaticTransfer(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam Double amount) {
        try {
            transactionService.programmaticTransfer(from, to, amount);
            return ResponseEntity.ok("Programmatic transfer successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Transfer failed: " + e.getMessage());
        }
    }
}
