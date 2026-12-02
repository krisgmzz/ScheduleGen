package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import model.Combination;
import sorting.SortCriterion;

public class MainWindow {
    static final Color SEA = new Color(0x0C4F68);
    static final Color MINT = new Color(0xCEF2DB);
    private static final Color MIST = new Color(0xF2F7F8);

    private final List<Combination> combinations;
    private final List<SortCriterion> criteria;

    private JList<Combination> list;
    private JComboBox<SortCriterion> order;
    private JLabel credits;
    private JTextArea verdict;
    private JScrollPane scheduleScroll;
    private WeeklySchedule schedule;

    public MainWindow(List<Combination> combinations, List<SortCriterion> criteria) {
        this.combinations = List.copyOf(combinations);
        this.criteria = List.copyOf(criteria);
    }

    public void show() {
        SwingUtilities.invokeLater(this::createAndShow);
    }

    private void createAndShow() {
        JFrame frame = new JFrame("CEmestre · Constructor de horarios");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(createContent());

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        frame.setSize(Math.min(1280, screen.width), Math.min(760, screen.height));
        frame.setMinimumSize(new Dimension(720, 480));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(MIST);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("CEmestre · Constructor de horarios");
        title.setOpaque(true);
        title.setBackground(SEA);
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        content.add(title, BorderLayout.NORTH);
        content.add(createSidebar(), BorderLayout.WEST);

        schedule = new WeeklySchedule();
        scheduleScroll = new JScrollPane(schedule);
        scheduleScroll.getVerticalScrollBar().setUnitIncrement(24);
        content.add(scheduleScroll, BorderLayout.CENTER);

        order.addActionListener(event -> sortCombinations());
        list.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelection();
            }
        });
        sortCombinations();

        return content;
    }

    private JPanel createSidebar() {
        order = new JComboBox<>(criteria.toArray(new SortCriterion[0]));
        order.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> source, Object value,
                    int index, boolean selected, boolean focused) {
                Object name = value instanceof SortCriterion
                        ? ((SortCriterion) value).getName() : value;
                return super.getListCellRendererComponent(source, name, index, selected, focused);
            }
        });

        JLabel orderLabel = new JLabel("Ordenar combinaciones por");
        orderLabel.setLabelFor(order);
        JPanel controls = new JPanel(new BorderLayout(0, 5));
        controls.setOpaque(false);
        controls.add(orderLabel, BorderLayout.NORTH);
        controls.add(order, BorderLayout.CENTER);

        list = new JList<>(new DefaultListModel<>());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectionBackground(SEA);
        list.setSelectionForeground(Color.WHITE);
        list.setFixedCellHeight(34);
        list.getAccessibleContext().setAccessibleName("Combinaciones de horario");
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> source, Object value,
                    int index, boolean selected, boolean focused) {
                Combination item = (Combination) value;
                String label = "#" + item.getId() + " · " + item.getStatusText()
                        + item.getRejectionReason().map(reason -> " · " + reason).orElse("");
                super.getListCellRendererComponent(source, label, index, selected, focused);
                setToolTipText(label);
                return this;
            }
        });
        ToolTipManager.sharedInstance().registerComponent(list);

        credits = new JLabel();
        credits.setOpaque(true);
        credits.setBackground(MINT);
        credits.setForeground(SEA);
        credits.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        verdict = new JTextArea(3, 18);
        verdict.setEditable(false);
        verdict.setLineWrap(true);
        verdict.setWrapStyleWord(true);
        verdict.setBackground(MIST);
        verdict.setBorder(BorderFactory.createEmptyBorder(5, 4, 0, 4));
        verdict.getAccessibleContext().setAccessibleName("Estado y motivo");

        JPanel details = new JPanel(new BorderLayout(0, 5));
        details.setOpaque(false);
        details.add(credits, BorderLayout.NORTH);
        details.add(verdict, BorderLayout.CENTER);

        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(300, 450));
        sidebar.add(controls, BorderLayout.NORTH);
        sidebar.add(new JScrollPane(list), BorderLayout.CENTER);
        sidebar.add(details, BorderLayout.SOUTH);
        return sidebar;
    }

    private void sortCombinations() {
        Combination previous = list.getSelectedValue();
        SortCriterion criterion = (SortCriterion) order.getSelectedItem();
        List<Combination> ordered = new ArrayList<>(combinations);
        Comparator<Combination> byId = Comparator.comparingInt(Combination::getId);
        ordered.sort(criterion == null ? byId : criterion.thenComparing(byId));

        DefaultListModel<Combination> rows = new DefaultListModel<>();
        rows.addAll(ordered);
        list.setValueIsAdjusting(true);
        list.setModel(rows);

        int index = ordered.indexOf(previous);
        if (!ordered.isEmpty()) {
            index = Math.max(0, index);
            list.setSelectedIndex(index);
            list.ensureIndexIsVisible(index);
        }
        list.setValueIsAdjusting(false);
        updateSelection();
    }

    private void updateSelection() {
        Combination selected = list.getSelectedValue();
        if (schedule.setCombination(selected)) {
            scheduleScroll.getViewport().setViewPosition(new Point());
        }

        if (selected == null) {
            credits.setText("Créditos: —");
            verdict.setText("No hay combinaciones para mostrar.");
        } else {
            credits.setText("Créditos totales: " + selected.getTotalCredits());
            verdict.setText(selected.getStatusText()
                    + selected.getRejectionReason()
                            .map(reason -> "\nMotivo: " + reason).orElse(""));
        }
    }
}

