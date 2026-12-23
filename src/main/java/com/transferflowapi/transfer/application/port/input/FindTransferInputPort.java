package com.transferflowapi.transfer.application.port.input;

import com.transferflowapi.transfer.application.result.TransferResult;

import java.util.UUID;

public interface FindTransferInputPort {

    TransferResult execute(UUID transferId);
}
