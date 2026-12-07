package com.kartify.api.exception;

public class PaymentCheckoutUnavailableException extends RuntimeException {
  public PaymentCheckoutUnavailableException(String message){
    super(message);
  }
}
