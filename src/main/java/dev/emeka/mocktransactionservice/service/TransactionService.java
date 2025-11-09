package dev.emeka.mocktransactionservice.service;

import dev.emeka.mocktransactionservice.payload.request.TransactionRequest;
import dev.emeka.mocktransactionservice.payload.response.TransactionResponse;

public interface TransactionService {
    TransactionResponse processTransaction(TransactionRequest transactionRequest);
}
