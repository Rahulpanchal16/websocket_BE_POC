package com.projectx.websocket.exception;

public class UserNotFoundException extends RuntimeException{
  public UserNotFoundException(String message,Throwable throwable) {
    super(message,throwable);
  }
}
