package com.mailroso.exception;

public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String m){
        super(m);
    }
}
