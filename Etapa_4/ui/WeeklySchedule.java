package ui;

import java.awt.*;
import javax.swing.*;
import model.Combination;
import model.Selection;
import model.TimeBlock;

import static ui.MainWindow.MINT;
import static ui.MainWindow.SEA;

final class WeeklySchedule extends JPanel {
    private static final String[] DAYS = {
        "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
    };
    private static final Color GRID = new Color(0xD9E5E9);
    private static final Color TEXT = new Color(0x123744);
    private static final int HOUR_WIDTH = 64;
    private static final int HEADER = 34;
    private static final int HOUR_HEIGHT = 112;
    private static final int MIN_WIDTH = HOUR_WIDTH + DAYS.length * 125;

    private Combination combination;
    private int firstMinute = 7 * 60;
    private int lastMinute = 13 * 60;

    WeeklySchedule() {
        super(null);
        setBackground(Color.WHITE);
        updatePreferredSize();
    }

    boolean setCombination(Combination selected) {
        if (combination == selected) {
            return false;
        }

        combination = selected;
        removeAll();
        int earliest = 1440;
        int latest = 0;

        if (selected != null) {
            for (Selection course : selected.getSelections()) {
                for (TimeBlock time : course.getBlocks()) {
                    earliest = Math.min(earliest, time.getStartMinute());
                    latest = Math.max(latest, time.getEndMinute());
                    add(new ClassBlock(course, time));
                }
            }
        }

        // Redondea los bordes de la cuadrícula a horas enteras.
        firstMinute = getComponentCount() == 0 ? 7 * 60 : (earliest / 60) * 60;
        lastMinute = getComponentCount() == 0 ? 13 * 60 : ((latest + 59) / 60) * 60;
        updatePreferredSize();
        revalidate();
        repaint();
        return true;
    }

    private void updatePreferredSize() {
        setPreferredSize(new Dimension(MIN_WIDTH, yFor(lastMinute) + 1));
    }

    @Override
    public void doLayout() {
        for (Component component : getComponents()) {
            ClassBlock block = (ClassBlock) component;
            TimeBlock time = block.time;
            int left = xFor(time.getDay());
            int right = xFor(time.getDay() + 1);
            int top = yFor(time.getStartMinute());
            int bottom = yFor(time.getEndMinute());
            block.setBounds(left + 2, top, right - left - 4, Math.max(1, bottom - top));
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.setColor(SEA);
        graphics.fillRect(0, 0, getWidth(), HEADER);
        graphics.setFont(getFont().deriveFont(Font.BOLD));
        graphics.setColor(Color.WHITE);
        graphics.drawString("Hora", 12, 22);

        for (int day = 0; day < DAYS.length; day++) {
            int width = graphics.getFontMetrics().stringWidth(DAYS[day]);
            int center = (xFor(day) + xFor(day + 1)) / 2;
            graphics.drawString(DAYS[day], center - width / 2, 22);
        }

        graphics.setFont(getFont());
        for (int minute = firstMinute; minute <= lastMinute; minute += 60) {
            int y = yFor(minute);
            graphics.setColor(GRID);
            graphics.drawLine(HOUR_WIDTH, y, getWidth(), y);
            graphics.setColor(TEXT);
            graphics.drawString(clock(minute), 12, y + (minute == lastMinute ? -4 : 15));
        }

        graphics.setColor(GRID);
        for (int day = 0; day <= DAYS.length; day++) {
            int x = xFor(day);
            graphics.drawLine(x, HEADER, x, yFor(lastMinute));
        }

        if (getComponentCount() == 0) {
            graphics.setColor(TEXT);
            String message = combination == null ? "Sin horario para mostrar."
                    : "Esta combinación no tiene bloques horarios.";
            graphics.drawString(message, HOUR_WIDTH + 12, HEADER + 23);
        }
    }

    private int xFor(int day) {
        return HOUR_WIDTH + day * (getWidth() - HOUR_WIDTH) / DAYS.length;
    }

    private int yFor(int minute) {
        return HEADER + (minute - firstMinute) * HOUR_HEIGHT / 60;
    }

    private static String clock(int minute) {
        return String.format("%02d:%02d", minute / 60, minute % 60);
    }

    private static final class ClassBlock extends JTextArea {
        private final TimeBlock time;

        ClassBlock(Selection course, TimeBlock time) {
            this.time = time;
            String hours = clock(time.getStartMinute()) + " – " + clock(time.getEndMinute());
            String text = course.getCode() + " · G" + course.getGroupNumber()
                    + "\n" + course.getName() + "\n" + hours;

            setText(text);
            setEditable(false);
            setLineWrap(true);
            setWrapStyleWord(true);
            setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            setBackground(MINT);
            setForeground(TEXT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 4, 1, 1, SEA),
                    BorderFactory.createEmptyBorder(2, 4, 2, 3)));
            setToolTipText(DAYS[time.getDay()] + " · " + text.replace("\n", " · "));
        }
    }
}
