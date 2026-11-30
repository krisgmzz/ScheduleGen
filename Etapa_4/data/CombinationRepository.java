package data;

import java.util.List;
import model.Combination;

//Contrato entre quien carga los datos (persona 1) y quien los muestra (persona 3). Es el "Target" del patrón Adapter: la interfaz solo conoce esto, no los JSON.

public interface CombinationRepository {
    // Devuelve todas las combinaciones (válidas y rechazadas), ya unidas con el catálogo.
    List<Combination> loadCombinations() throws DataLoadException;
}
