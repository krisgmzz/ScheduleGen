package sorting;

import model.Combination;
import model.ScheduleMetrics;

// Criterio de ordenamiento: menos días en el TEC primero.
public class FewestDaysCriterion implements SortCriterion {
    @Override public String getName() { return "Menos días en el TEC"; }

    @Override
    public int compare(Combination a, Combination b) {
        return Integer.compare(ScheduleMetrics.daysOnCampus(a), ScheduleMetrics.daysOnCampus(b));
    }
}
