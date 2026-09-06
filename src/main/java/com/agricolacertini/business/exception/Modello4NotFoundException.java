package com.agricolacertini.business.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class Modello4NotFoundException extends RuntimeException {

    public Modello4NotFoundException(String message) {
        super(message);
    }
}
