package com.kartify.api.exception;

public class TokenAlreadyConsumedException extends RuntimeException {
  public TokenAlreadyConsumedException(String message){
    super(message);
  }
}
