package com.ndr.biblioteca.exception;

public class BusinessException extends  RuntimeException{
    public BusinessException(String message){
        super(message);
    }
}
