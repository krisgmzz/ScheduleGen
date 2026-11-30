package sorting;

import model.Combination;
import model.ScheduleMetrics;

// Hora promedio de inicio, de menor a mayor. 
public class EarliestAverageStartCriterion implements SortCriterion {
    @Override public String getName() { return "Hora promedio de inicio"; }

    @Override
    public int compare(Combination a, Combination b) {
        return Double.compare(ScheduleMetrics.averageStartMinute(a), ScheduleMetrics.averageStartMinute(b));
    }
}
