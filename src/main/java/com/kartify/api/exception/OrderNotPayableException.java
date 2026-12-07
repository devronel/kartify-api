package com.kartify.api.exception;

public class OrderNotPayableException extends RuntimeException {
  public OrderNotPayableException(String message){
    super(message);
  }
}
