package com.transferflowapi.transfer.application.exception;

import java.util.UUID;

public class TransferNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final UUID transferId;

    public TransferNotFoundException(UUID transferId) {

        super(
                "Agendamento de transferência não encontrado: "
                        + transferId
        );

        this.transferId = transferId;
    }

    public UUID getTransferId() {
        return transferId;
    }
}
