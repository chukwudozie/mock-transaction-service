package dev.emeka.mocktransactionservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MockTransactionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MockTransactionServiceApplication.class, args);
        System.out.println("""
                ╔══════════════════════════════════════════════════════════════╗
                ║   Mock Transaction Service Started on Port 8081              ║
                ║   Endpoint: POST http://localhost:8081/api/v1/transactions   ║
                ╚══════════════════════════════════════════════════════════════╝
                """);
    }

}
