package com.separ.roster;

public class RosterFileException extends RuntimeException {

    public RosterFileException(String message) {
        super(message);
    }

    public RosterFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
