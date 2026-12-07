package com.fitai.fitai.exception;

public class TooManyRequestsException extends RuntimeException {
   public TooManyRequestsException(String message) {
      super(message);
   }
}