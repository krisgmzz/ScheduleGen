package ui;

import java.util.List;
import model.Combination;
import sorting.SortCriterion;

// Ventana principal, por ahora no está implementado, todo corrosponde a la persona 3. No debe validar ni modificar los datos, solo mostrarlos.
public class MainWindow {
    private final List<Combination> combinations;
    private final List<SortCriterion> criteria;

    public MainWindow(List<Combination> combinations, List<SortCriterion> criteria) {
        this.combinations = combinations;
        this.criteria = criteria;
    }

    public void show() {
        System.out.println("MainWindow: " + combinations.size() + " combinaciones, "
                + criteria.size() + " criterios (interfaz pendiente)");
    }
}
