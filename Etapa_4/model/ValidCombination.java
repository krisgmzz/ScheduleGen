package model;

import java.util.List;
import java.util.Optional;

// Combinación válida, que cumple todas las reglas de Prolog.
public class ValidCombination extends Combination {

    public ValidCombination(int id, List<Selection> selections, int totalCredits) {
        super(id, selections, totalCredits);
    }

    @Override public boolean isValid() { return true; }
    @Override public String getStatusText() { return "Válida"; }
    @Override public Optional<String> getRejectionReason() { return Optional.empty(); }
}
