package com.transferflowapi.transfer.domain.exception;

public class InvalidTransferException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidTransferException(String message) {
        super(message);
    }
}
