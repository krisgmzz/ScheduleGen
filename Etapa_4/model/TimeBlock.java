package model;

// Bloque horario de un grupo, con día y hora de inicio y fin.
public class TimeBlock {
    private final int day;          // 0=lunes, 1=martes, ..., 6=domingo (igual que en C)
    private final int startMinute;  // minutos desde medianoche (inclusive)
    private final int endMinute;    // minutos desde medianoche (exclusive)

    public TimeBlock(int day, int startMinute, int endMinute) {
        if (day < 0 || day > 6) {
            throw new IllegalArgumentException("Día fuera de rango (0-6): " + day);
        }
        if (startMinute < 0 || endMinute > 1440 || startMinute >= endMinute) {
            throw new IllegalArgumentException(
                "Horas inválidas: " + startMinute + "-" + endMinute);
        }
        this.day = day;
        this.startMinute = startMinute;
        this.endMinute = endMinute;
    }

    public int getDay() { return day; }
    public int getStartMinute() { return startMinute; }
    public int getEndMinute() { return endMinute; }
    public int getDurationMinutes() { return endMinute - startMinute; }
}
