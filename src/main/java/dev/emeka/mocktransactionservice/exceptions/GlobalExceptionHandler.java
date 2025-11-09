package dev.emeka.mocktransactionservice.exceptions;



import dev.emeka.mocktransactionservice.exceptions.custom.ApiException;
import dev.emeka.mocktransactionservice.payload.response.TransactionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {




    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<TransactionResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        log.error("Validation failed in mock service: {}", ex.getMessage());

        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName, errorMessage);
        });

        String errorMessage = validationErrors.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining(", "));

        String transactionId = extractTransactionId(ex);

        TransactionResponse response = new TransactionResponse(
                transactionId, false, "Validation failed: " + errorMessage);

        log.error("Returning validation error response: {}", response);

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Handle ApiException - Return TransactionResponse
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<TransactionResponse> handleApiException(ApiException ex) {
        log.error("API Exception in mock service: {}", ex.getMessage());

        TransactionResponse response = new TransactionResponse(
                null,
                false,
                ex.getMessage()
        );

        return new ResponseEntity<>(response, status(ex.getCode()));
    }

    /**
     * Handle generic exceptions - Return TransactionResponse
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<TransactionResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error in mock service", ex);
        String errorMessage;

        if (ex instanceof HttpMessageNotReadableException) {
            errorMessage = "Required request body is missing";
        }else {
            errorMessage = "Internal server error: " + ex.getMessage();
        }

        TransactionResponse response = new TransactionResponse(null, false,errorMessage);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }


    private String extractTransactionId(MethodArgumentNotValidException ex) {
        try {
            Object target = ex.getBindingResult().getTarget();
            if (target != null) {
                var field = target.getClass().getDeclaredField("transactionId");
                field.setAccessible(true);
                Object value = field.get(target);
                return value != null ? value.toString() : "UNKNOWN";
            }
        } catch (Exception e) {
            log.debug("Could not extract transactionId from validation error: {}", e.getMessage());
        }
        return "UNKNOWN";
    }







    public static HttpStatus status(int code){
        return (switch (code) {
            case 200 -> HttpStatus.OK;
            case 201 -> HttpStatus.CREATED;
            case 202 -> HttpStatus.ACCEPTED;
            case 400 -> HttpStatus.BAD_REQUEST;
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 405 -> HttpStatus.CONFLICT;
            case 406 -> HttpStatus.NOT_ACCEPTABLE;
            case 417 -> HttpStatus.EXPECTATION_FAILED;
            case 503, 504  -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        });
    }
}
