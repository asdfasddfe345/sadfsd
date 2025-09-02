package com.example.account_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;
import com.example.account_service.entity.Account;
import com.example.account_service.dto.TransactionDto;
import com.example.account_service.feign.TransactionClient;
import com.example.account_service.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin("*")


public class AccountController {
	
	@Autowired
    private AccountService accountService;

    @Autowired
    private TransactionClient transactionClient;
	
	@PostMapping
	public ResponseEntity<Account> createAccount(@RequestBody Account account) {
        Account createdAccount = accountService.createAccount(account);
        return ResponseEntity.ok(createdAccount);
    }
	
	@PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(@PathVariable("id") Long accountId,
                                                 @RequestBody Account account) {
        Account updatedAccount = accountService.updateAccount(accountId, account);
        if (updatedAccount != null) {
            return ResponseEntity.ok(updatedAccount);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete account
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable("id") Long accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.noContent().build();
    }
 
    @GetMapping
    public ResponseEntity<List<Account>> getAccountsForCurrentUser() {
        List<Account> accounts = accountService.getAllAccountsByUser();
        return ResponseEntity.ok(accounts);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable("id") Long accountId) {
        Account account = accountService.getAccountById(accountId);
        if (account != null) {
            return ResponseEntity.ok(account);
        } else {
            return ResponseEntity.notFound().build();
        }
        
    }

    // Proxy endpoint to fetch transactions (statements) for an account via transaction-service
    @GetMapping("/{id}/statements")
    public ResponseEntity<List<TransactionDto>> getAccountStatements(
            @PathVariable("id") Long accountId,
            @RequestHeader(name = "Authorization", required = false) String authorization) {
        if (authorization == null || authorization.isBlank()) {
            return ResponseEntity.status(401).build();
        }
        List<TransactionDto> txns = transactionClient.getTransactionsByAccountId(accountId, authorization);
        return ResponseEntity.ok(txns);
    }
    
	
	

}
