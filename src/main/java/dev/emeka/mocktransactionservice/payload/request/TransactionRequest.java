package dev.emeka.mocktransactionservice.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class TransactionRequest {
    @NotBlank(message = "Transaction Id is required")
    private String transactionId;
    @NotBlank(message = "From Account is required")
    private String fromAccount;
    @NotBlank(message = "To Account is required")
    private String toAccount;
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;
}
