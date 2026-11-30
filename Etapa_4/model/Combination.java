package model;

import java.util.List;
import java.util.Optional;

// Combinación de materias seleccionadas por un estudiante. Contiene la lista de selecciones y el total de créditos. La validez y la razón de rechazo se delegan a las subclases, que son creadas por el adaptador PrologJsonAdapter.
public abstract class Combination {
    private final int id;
    private final List<Selection> selections;
    private final int totalCredits;

    protected Combination(int id, List<Selection> selections, int totalCredits) {
        this.id = id;
        this.selections = List.copyOf(selections);
        this.totalCredits = totalCredits;
    }

    public int getId() { return id; }
    public List<Selection> getSelections() { return selections; }
    public int getTotalCredits() { return totalCredits; }

    // true si Prolog dijo que cumple todas las reglas.
    public abstract boolean isValid();

    // Texto corto para mostrar en la lista, por ejemplo "Válida" o "Rechazada".
    public abstract String getStatusText();

    // Razón de rechazo legible; vacío si la combinación es válida.
    public abstract Optional<String> getRejectionReason();
}
