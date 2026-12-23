package com.transferflowapi.transfer.domain.exception;

public class FeeNotApplicableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final long daysInAdvance;

    public FeeNotApplicableException(long daysInAdvance) {
        super(
                "Não existe taxa aplicável para o prazo de "
                        + daysInAdvance
                        + " dias."
        );

        this.daysInAdvance = daysInAdvance;
    }

    public long getDaysInAdvance() {
        return daysInAdvance;
    }
}
