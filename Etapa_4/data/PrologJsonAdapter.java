package data;

import java.nio.file.Path;
import java.util.List;
import model.Combination;

// Adapter que convierte los resultados de Prolog (JSON) en combinaciones (objetos Java) y las une con el catálogo (JSON). Implementa CombinationRepository para que la interfaz no dependa de los JSON ni de Prolog.

public class PrologJsonAdapter implements CombinationRepository {
    private final Path prologResult;
    private final Path catalog;

    public PrologJsonAdapter(Path prologResult, Path catalog) {
        this.prologResult = prologResult;
        this.catalog = catalog;
    }

    @Override
    public List<Combination> loadCombinations() throws DataLoadException {
        throw new UnsupportedOperationException("TODO persona 1");
    }
}
