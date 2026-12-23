package com.transferflowapi.transfer.application.port.input;

import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.result.TransferResult;

public interface CreateTransferInputPort {

    TransferResult execute(CreateTransferCommand command);
}
