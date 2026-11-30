package sorting;

import java.util.Comparator;
import model.Combination;

// Criterio de ordenamiento, para poder ordenar combinaciones según distintos criterios.
public interface SortCriterion extends Comparator<Combination> {
    String getName();
}
