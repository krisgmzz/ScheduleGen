package sorting;

import model.Combination;
import model.ScheduleMetrics;

// Criterio de ordenamiento: menos huecos entre clases primero.
public class FewestGapsCriterion implements SortCriterion {
    @Override public String getName() { return "Menos huecos"; }

    @Override
    public int compare(Combination a, Combination b) {
        return Integer.compare(ScheduleMetrics.totalGapMinutes(a), ScheduleMetrics.totalGapMinutes(b));
    }
}
