package dev.emeka.mocktransactionservice.service.impl;

import dev.emeka.mocktransactionservice.payload.request.TransactionRequest;
import dev.emeka.mocktransactionservice.payload.response.TransactionResponse;
import dev.emeka.mocktransactionservice.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final Random random = new Random();
//    private int requestCount = 0;
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final Map<String, TransactionResponse> recentTransactions = new ConcurrentHashMap<>();

    @Override
    public TransactionResponse processTransaction(TransactionRequest request) {
        log.info("═══════════════════════════════════════════════════════════");
        int count = requestCount.incrementAndGet();
        String txnId = request.getTransactionId();
        log.info("Request #{}: Transaction ID: {}", count, request.getTransactionId());
        log.info("From: {} → To: {} | Amount: {}", request.getFromAccount(), request.getToAccount(), request.getAmount());
        try {
            if (recentTransactions.containsKey(txnId)) {
                log.warn("Duplicate transaction ID: {} - Returning previous result", txnId);
                TransactionResponse cached = recentTransactions.get(txnId);
                log.info("═══════════════════════════════════════════════════════════");
                return new TransactionResponse(cached.getTransactionId(), cached.isSuccess(),
                        cached.getMessage() + " (duplicate)");
            }
            Thread.sleep(100 + random.nextInt(400));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        boolean success = determineSuccess(request);
        String message = success ? "Transaction processed successfully" : getFailureReason(request);

        TransactionResponse response =  new TransactionResponse(
                request.getTransactionId(), success, message);
        recentTransactions.put(txnId, response);
        cleanUpOldTransactions();
        log.info("Response: {} - {}", success ? "SUCCESS ✓" : "FAILED ✗", message);
        log.info("═══════════════════════════════════════════════════════════");
        return response;

    }

    private void cleanUpOldTransactions() {
        if (recentTransactions.size() > 100) {
            String oldestKey = recentTransactions.keySet().iterator().next();
            recentTransactions.remove(oldestKey);
            log.debug("Cleared old transaction: {}", oldestKey);
        }
    }


    private boolean determineSuccess(TransactionRequest request) {
        if ("999".equals(request.getFromAccount())) {
            return false;
        }

        if ("000".equals(request.getToAccount())) {
            return false;
        }

        if (request.getAmount().compareTo(new BigDecimal("10000")) > 0) {
            return false;
        }
        return random.nextInt(10) != 0;
    }

    private String getFailureReason(TransactionRequest request) {
        if ("999".equals(request.getFromAccount())) {
            return "Insufficient funds";
        }
        if ("000".equals(request.getToAccount())) {
            return "Invalid account number";
        }
        if (request.getAmount().compareTo(new BigDecimal("10000")) > 0) {
            return "Transaction amount exceeds limit";
        }
        return "Transaction declined";
    }
}
