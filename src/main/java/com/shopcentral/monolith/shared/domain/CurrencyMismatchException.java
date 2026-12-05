package com.shopcentral.monolith.shared.domain;

/** Arithmetic between two currencies. There is no right answer, so there is an exception. */
public class CurrencyMismatchException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public CurrencyMismatchException(Money left, Money right) {
        super("Cannot combine " + left.currency() + " with " + right.currency() + " (" + left + ", " + right + ")");
    }
}
