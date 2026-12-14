package com.qinghe.qingheai.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String message)
    {
        super(message);
    }
}
