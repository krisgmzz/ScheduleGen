package sorting;

import java.util.List;

// Fábrica de criterios de ordenamiento, para no tener que instanciarlos uno por uno en Main.
public final class CriterionFactory {
    private CriterionFactory() { }

    public static List<SortCriterion> createAll() {
        return List.of(
            new FewestDaysCriterion(),
            new FewestGapsCriterion(),
            new EarliestAverageStartCriterion(),
            new EarliestAverageEndCriterion()
        );
    }
}
