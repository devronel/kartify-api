package com.kartify.api.exception;

public class EmailAlreadyVerifiedException extends RuntimeException {
  public EmailAlreadyVerifiedException(String message){
    super(message);
  }
}
