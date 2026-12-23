package com.transferflowapi.transfer.application.port.input;

import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;

public interface SimulateTransferFeeInputPort {

    TransferFeeSimulationResult execute(
            SimulateTransferFeeCommand command
    );
}
