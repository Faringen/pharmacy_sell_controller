package com.pharmacy.pharmacy_sell_server.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


public class BusinessException extends ResponseStatusException {
    public BusinessException(HttpStatus status,String message) {
        super(status,message);
    }

    public static BusinessException badRequest(String msg){return new BusinessException(HttpStatus.BAD_REQUEST, msg);}
    public static BusinessException notFound(String msg){return new BusinessException(HttpStatus.NOT_FOUND, msg);}
    public static BusinessException conflict(String msg){return new BusinessException(HttpStatus.CONFLICT, msg);}

}
