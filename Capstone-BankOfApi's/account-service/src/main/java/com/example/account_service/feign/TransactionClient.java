package com.example.account_service.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.example.account_service.dto.TransactionDto;

@FeignClient(name = "transaction-service")
public interface TransactionClient {

    @GetMapping("/api/transfers/account/{accountId}")
    List<TransactionDto> getTransactionsByAccountId(
            @PathVariable("accountId") Long accountId,
            @RequestHeader("Authorization") String authorization);
}
