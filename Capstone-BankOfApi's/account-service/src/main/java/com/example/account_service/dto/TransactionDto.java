package com.example.account_service.dto;

import java.time.LocalDateTime;

public class TransactionDto {
    private Long transactionId;
    private Long fromAccountId;
    private Long toAccountId;
    private Double amount;
    private String transactiontype;
    private LocalDateTime date_transaction;
    private Long accountId;
    private Long userId;

    public Long getTransactionId() { return transactionId; }
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }

    public Long getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(Long fromAccountId) { this.fromAccountId = fromAccountId; }

    public Long getToAccountId() { return toAccountId; }
    public void setToAccountId(Long toAccountId) { this.toAccountId = toAccountId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getTransactiontype() { return transactiontype; }
    public void setTransactiontype(String transactiontype) { this.transactiontype = transactiontype; }

    public LocalDateTime getDate_transaction() { return date_transaction; }
    public void setDate_transaction(LocalDateTime date_transaction) { this.date_transaction = date_transaction; }

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}

