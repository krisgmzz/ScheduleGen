package app;

import data.CombinationRepository;
import data.DataLoadException;
import data.SampleCombinationRepository;
import java.util.List;
import model.Combination;
import sorting.CriterionFactory;
import ui.MainWindow;

public class Main {
    public static void main(String[] args) {
        CombinationRepository repository = new SampleCombinationRepository(); 
        try {
            List<Combination> combinations = repository.loadCombinations(); // Crear combinaciones de prueba
            new MainWindow(combinations, CriterionFactory.createAll()).show(); // Mostrar la ventana principal con las combinaciones y criterios
        } catch (DataLoadException e) {
            System.err.println("Error al cargar los datos: " + e.getMessage()); // Manjar el error de carga de datos
            System.exit(1);
        }
    }
}
