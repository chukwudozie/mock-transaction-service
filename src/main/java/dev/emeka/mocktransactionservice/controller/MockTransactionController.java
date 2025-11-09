package dev.emeka.mocktransactionservice.controller;

import dev.emeka.mocktransactionservice.payload.request.TransactionRequest;
import dev.emeka.mocktransactionservice.payload.response.TransactionResponse;
import dev.emeka.mocktransactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor

public class MockTransactionController {

    private final TransactionService transactionService;
    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> processBulkTransaction(@RequestBody @Valid TransactionRequest request){
        return ResponseEntity.ok(transactionService.processTransaction(request));
    }
}
