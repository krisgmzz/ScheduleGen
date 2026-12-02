package app;

import data.CombinationRepository;
import data.DataLoadException;
import data.PrologJsonAdapter;
import data.SampleCombinationRepository;
import java.nio.file.Path;
import java.util.List;
import model.Combination;
import sorting.CriterionFactory;
import ui.MainWindow;

public class Main {
    public static void main(String[] args) {
        CombinationRepository repository;
        if (args.length == 0 || (args.length == 1 && "--demo".equals(args[0]))) {
            repository = new SampleCombinationRepository();
        } else if (args.length == 2) {
            repository = new PrologJsonAdapter(Path.of(args[0]), Path.of(args[1]));
        } else {
            System.err.println("Uso: java -jar ScheduleGen.jar [Resultado.json Catalogo.json]");
            System.err.println("Para iniciar con datos de prueba: java -jar ScheduleGen.jar --demo");
            System.exit(2);
            return;
        }
        try {
            List<Combination> combinations = repository.loadCombinations();
            new MainWindow(combinations, CriterionFactory.createAll()).show();
        } catch (DataLoadException e) {
            System.err.println("Error al cargar los datos: " + e.getMessage());
            System.exit(1);
        }
    }
}
