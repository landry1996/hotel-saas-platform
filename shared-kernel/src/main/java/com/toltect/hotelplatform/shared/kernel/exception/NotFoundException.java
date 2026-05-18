package com.toltect.hotelplatform.shared.kernel.exception;

public class NotFoundException extends BusinessException {
    public NotFoundException(String message) {
        super(message);
    }
}
