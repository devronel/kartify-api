package com.kartify.api.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.kartify.api.security.ratelimit.RateLimitExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    
    // --- Handles @Valid failures (e.g. missing firstName, invalid email) ---
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        
        Map<String, String> fieldErrors = new HashMap<>();
        for (ObjectError error : ex.getBindingResult().getAllErrors()) {
            if (error instanceof FieldError fieldError) {
                fieldErrors.put(fieldError.getField(), error.getDefaultMessage());
            } else {
                if("productCreateRequest".equals(error.getObjectName())){
                    fieldErrors.put("variants", error.getDefaultMessage());
                }else{
                    fieldErrors.put(error.getObjectName(), error.getDefaultMessage());
                }
            }
        }

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNPROCESSABLE_CONTENT.value());
        body.put("message", "Validation failed");
        body.put("errors", fieldErrors);

        return ResponseEntity.unprocessableContent().body(body);
    }


    // --- Custom Exception That Carries the Field Name ---
    @ExceptionHandler(FieldValidationException.class)
    public ResponseEntity<Map<String, Object>> handleFieldValidation(FieldValidationException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        
        fieldErrors.put(ex.getField(), ex.getMessage());

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNPROCESSABLE_CONTENT.value());
        body.put("code", "VALIDATION_FAILED");
        body.put("message", "Validation failed");
        body.put("errors", fieldErrors);

        return ResponseEntity.unprocessableContent().body(body);
    }


    // --- Handles your custom errors, e.g. "Email is already registered" ---
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        
        log.warn("Invalid argument", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("code", "BAD_REQUEST");
        body.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(body);
    }


    // --- Catch-all fallback for anything unexpected ---
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        
        log.warn("Unexpected server error occurred", ex);
        
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("code", "SERVER_ERROR");
        body.put("error", "An unexpected error occurred.");

        return ResponseEntity.internalServerError().body(body);
    }


    // --- Exception Handler for Invalid Token ---
    @ExceptionHandler(PasswordResetException.class)
    public ResponseEntity<Map<String, Object>> handlePasswordResetException(PasswordResetException ex) {

        log.warn("Password Reset Problem", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("code", "PASSWORD_RESET_ERROR");
        body.put("message", ex.getMessage());
        return ResponseEntity.badRequest().body(body);
    }


    // Exception handler for resource not found like finding data in the database
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {

        log.warn("Resource Not Found", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("code", "RESOURCE_NOT_FOUND");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }


    // Exception handler for Insufficient Product Stock
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientStock(InsufficientStockException ex) {

        log.warn("Insufficient Stock", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("code", "INSUFFICIENT_STOCK");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);

    }


    // Exception handler for Payment Provider error if it reject the request
    @ExceptionHandler(PaymentCreationRejectedException.class)
    public ResponseEntity<Map<String, Object>> handlePaymentCreateRejected(PaymentCreationRejectedException ex) {

        log.warn("We couldn't create your payment session. Your order has been created, but payment setup was unsuccessful. Please try again.", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_GATEWAY.value());
        body.put("code", "PAYMENT_REJECTED");
        body.put("message", "We couldn't create your payment session. Your order has been created, but payment setup was unsuccessful. Please try again.");

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);

    }


    // Exception handler for Payment creation unknown, cause by possible request timeout
    @ExceptionHandler(PaymentCreationUnknownException.class)
    public ResponseEntity<Map<String, Object>> handlePaymentCreationUnknown(PaymentCreationUnknownException ex) {

        log.warn("We couldn't confirm whether your payment session was created. Please check your order before trying again.", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.GATEWAY_TIMEOUT.value());
        body.put("code", "PAYMENT_CREATION_UNKNOWN");
        body.put("message", "We couldn't confirm whether your payment session was created. Please check your order before trying again.");

        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(body);

    }


    // 422 with every unavailable cart item in errors.items (order was rolled back, nothing saved)
    @ExceptionHandler(CartItemsUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleCartItemUnavailable(CartItemsUnavailableException ex) {

        log.warn("Checkout blocked: unavailable cart items {}", ex.getProblems(), ex);

        Map<String, Object> errors = new HashMap<>();
        errors.put("items", ex.getProblems());

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.UNPROCESSABLE_CONTENT.value());
        body.put("code", "CART_ITEMS_UNAVAILABLE");
        body.put("message", "Some items in your cart are unavailable.");
        body.put("errors", errors);

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(body);

    }


    // Exception handler if order not payable possible or is expired and status not pending
    @ExceptionHandler(OrderNotPayableException.class)
    public ResponseEntity<Map<String, Object>> handleOrderNotPayment(OrderNotPayableException ex) {

        log.warn("Order not payable ", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("code", "ORDER_NOT_PAYABLE");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);

    }


    // Exception handler if order not payable possible or is expired and status not pending
    @ExceptionHandler(PaymentCheckoutUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handlePaymentCheckoutUnavailable(PaymentCheckoutUnavailableException ex) {

        log.warn("Payment Checkout Unavailable ", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("code", "PAYMENT_CHECKOUT_UNAVAILABLE");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);

    }


    // Exception handler if token is expired
    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<Map<String, Object>> handleTokenExpired(TokenExpiredException ex) {

        log.warn("TOKEN_EXPIRED ", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.GONE.value());
        body.put("code", "TOKEN_EXPIRED");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.GONE).body(body);

    }


    // Exception handler if token is expired
    @ExceptionHandler(TokenAlreadyConsumedException.class)
    public ResponseEntity<Map<String, Object>> handleTokenAlreadyConsumed(TokenAlreadyConsumedException ex) {

        log.warn("TOKEN_ALREADY_CONSUMED ", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.GONE.value());
        body.put("code", "TOKEN_ALREADY_CONSUMED");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.GONE).body(body);

    }


    // Exception handler if email already verified
    @ExceptionHandler(EmailAlreadyVerifiedException.class)
    public ResponseEntity<Map<String, Object>> handleEmailAlreadyVerified(EmailAlreadyVerifiedException ex) {

        log.warn("EMAIL_ALREADY_VERIFIED ", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("code", "EMAIL_ALREADY_VERIFIED");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);

    }


    // Exception handler if to many request
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<Map<String, Object>> handleRateLimitExceeded(RateLimitExceededException ex) {

        log.warn("RATE_LIMIT_EXCEEDED ", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
        body.put("code", "RATE_LIMIT_EXCEEDED");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(body);

    }
}
