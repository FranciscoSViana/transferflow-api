package com.transferflowapi.transfer.application.port.input;

import com.transferflowapi.transfer.application.result.TransferResult;

import java.util.List;

public interface ListTransfersInputPort {

    List<TransferResult> execute();
}
