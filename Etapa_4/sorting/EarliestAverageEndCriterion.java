package sorting;

import model.Combination;
import model.ScheduleMetrics;

// Cuarto criterio (libre, lo define el grupo): hora promedio de salida más temprana primero.
public class EarliestAverageEndCriterion implements SortCriterion {
    @Override public String getName() { return "Hora promedio de salida"; }

    @Override
    public int compare(Combination a, Combination b) {
        return Double.compare(ScheduleMetrics.averageEndMinute(a), ScheduleMetrics.averageEndMinute(b));
    }
}
