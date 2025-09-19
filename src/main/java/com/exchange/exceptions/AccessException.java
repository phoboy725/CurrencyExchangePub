package com.exchange.exceptions;

import java.awt.event.FocusEvent;

public class AccessException extends RuntimeException {

    public AccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
