package model;

import java.util.List;
import java.util.Optional;

// Combinación rechazada por Prolog, con la primera regla que violó.
public class RejectedCombination extends Combination {
    private final String reasonCode; // código tal como lo exporta Prolog

    public RejectedCombination(int id, List<Selection> selections, int totalCredits,
                               String reasonCode) {
        super(id, selections, totalCredits);
        this.reasonCode = reasonCode;
    }

    public String getReasonCode() { return reasonCode; }

    @Override public boolean isValid() { return false; }
    @Override public String getStatusText() { return "Rechazada"; }

    @Override
    public Optional<String> getRejectionReason() {
        return Optional.of(labelFor(reasonCode));
    }

    // Traduce los códigos de Prolog a texto legible; un código nuevo se muestra tal cual.
    private static String labelFor(String code) {
        switch (code) {
            case "balance_entre_carreras": return "Balance entre carreras";
            case "limite_por_area":        return "Límite por área";
            case "incompatibilidad":       return "Cursos incompatibles";
            default:                       return code;
        }
    }
}
