package com.btg.pactual.funds.exception;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public static String messageForFund(String fundName) {
        return "No tiene saldo disponible para vincularse al fondo " + fundName;
    }
}
