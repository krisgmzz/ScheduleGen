package app;

import data.CombinationRepository;
import data.DataLoadException;
import data.SampleCombinationRepository;
import java.util.List;
import model.Combination;
import sorting.CriterionFactory;
import ui.MainWindow;

// descomentar cuando este el adapter 
//import data.PrologJsonAdapter;
//import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        //descomentar cuando este el adapter, sustituir la línea actual de SampleCombination por todo lo que está comentado
        /*if (args.length != 0 && args.length != 2) {
        System.err.println("Uso: java -jar ScheduleGen.jar [Resultado.json Catalogo.json]");
        return;
        }
        CombinationRepository repository = args.length == 0
        ? new SampleCombinationRepository()
        : new PrologJsonAdapter(Path.of(args[0]), Path.of(args[1])); /* /* */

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
