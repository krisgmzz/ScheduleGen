package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;


public final class ScheduleMetrics {
    private ScheduleMetrics() { }

    public static int daysOnCampus(Combination combination) {
        return blocksByDay(combination).size();
    }

    public static int totalGapMinutes(Combination combination) {
        int total = 0;
        for (List<TimeBlock> dayBlocks : blocksByDay(combination).values()) {
            int latestEnd = dayBlocks.get(0).getEndMinute();
            for (int i = 1; i < dayBlocks.size(); i++) {
                TimeBlock block = dayBlocks.get(i);
                total += Math.max(0, block.getStartMinute() - latestEnd);
                latestEnd = Math.max(latestEnd, block.getEndMinute());
            }
        }
        return total;
    }

    public static double averageStartMinute(Combination combination) {
        Map<Integer, List<TimeBlock>> byDay = blocksByDay(combination);
        if (byDay.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (List<TimeBlock> dayBlocks : byDay.values()) {
            sum += dayBlocks.get(0).getStartMinute(); // la lista está ordenada por inicio
        }
        return sum / byDay.size();
    }

    public static double averageEndMinute(Combination combination) {
        Map<Integer, List<TimeBlock>> byDay = blocksByDay(combination);
        if (byDay.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (List<TimeBlock> dayBlocks : byDay.values()) {
            int latestEnd = 0;
            for (TimeBlock block : dayBlocks) {
                latestEnd = Math.max(latestEnd, block.getEndMinute());
            }
            sum += latestEnd;
        }
        return sum / byDay.size();
    }

    // Agrupa los bloques de todas las selecciones por día (de lunes a domingo),
    // y cada día queda ordenado por hora de inicio.
    private static Map<Integer, List<TimeBlock>> blocksByDay(Combination combination) {
        Map<Integer, List<TimeBlock>> byDay = new TreeMap<>();
        for (Selection selection : combination.getSelections()) {
            for (TimeBlock block : selection.getBlocks()) {
                byDay.computeIfAbsent(block.getDay(), day -> new ArrayList<>()).add(block);
            }
        }
        for (List<TimeBlock> dayBlocks : byDay.values()) {
            dayBlocks.sort(Comparator.comparingInt(TimeBlock::getStartMinute));
        }
        return byDay;
    }
}

