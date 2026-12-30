package com.separ.roster;

import java.util.List;

public class RosterValidationException extends RuntimeException {

    private final List<RosterExcelParser.RowError> errors;

    public RosterValidationException(List<RosterExcelParser.RowError> errors) {
        super("Roster contains invalid rows.");
        this.errors = List.copyOf(errors);
    }

    public List<RosterExcelParser.RowError> getErrors() {
        return errors;
    }
}
