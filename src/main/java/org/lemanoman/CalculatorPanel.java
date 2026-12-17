package org.lemanoman;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Mode 3: the difference between two dates, and the sum of as many periods as you like. */
class CalculatorPanel extends JPanel {

    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern(DATE_PATTERN);

    private record Interval(LocalDateTime from, LocalDateTime to) {
        Duration length() {
            return Duration.between(from, to);
        }
    }

    private final JSpinner fromField = DateFields.create(DATE_PATTERN, LocalDateTime.now().truncatedTo(ChronoUnit.DAYS));
    private final JSpinner toField = DateFields.create(DATE_PATTERN, now());
    private final JLabel difference = Theme.label(" ", 22f, Theme.ACCENT);
    private final JLabel differenceExact = Theme.label(" ", 15f, Theme.MUTED);

    private final List<Interval> intervals = new ArrayList<>();
    private final IntervalTable tableModel = new IntervalTable();
    private final JTable table = new JTable(tableModel);
    private final JButton removeButton = new JButton("Remove selected");
    private final JButton clearButton = new JButton("Clear all");
    private final JLabel total = Theme.label(" ", 22f, Theme.ACCENT);
    private final JLabel totalExact = Theme.label(" ", 15f, Theme.MUTED);

    CalculatorPanel() {
        super(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));

        JButton addButton = new JButton("Add to sum");
        addButton.addActionListener(e -> addInterval());
        removeButton.addActionListener(e -> removeSelected());
        clearButton.addActionListener(e -> {
            intervals.clear();
            intervalsChanged();
        });
        fromField.addChangeListener(e -> updateDifference());
        toField.addChangeListener(e -> updateDifference());
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(170);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(460);

        add(column(
                row(Theme.label("From", 15f, Theme.TEXT), fromField, nowButton(fromField),
                        Box.createHorizontalStrut(12),
                        Theme.label("To", 15f, Theme.TEXT), toField, nowButton(toField)),
                row(difference),
                row(differenceExact),
                row(addButton)), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(column(
                row(removeButton, clearButton),
                row(Theme.label("Total", 22f, Theme.TEXT), total),
                row(totalExact)), BorderLayout.SOUTH);

        updateDifference();
        intervalsChanged();
    }

    private static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private static JButton nowButton(JSpinner field) {
        JButton button = new JButton("Now");
        button.addActionListener(e -> DateFields.write(field, now()));
        return button;
    }

    private static JPanel row(Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component component : components) {
            row.add(component);
        }
        return row;
    }

    private static JPanel column(JComponent... rows) {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        for (JComponent row : rows) {
            column.add(row);
        }
        return column;
    }

    /** The period in the two fields, with the earlier date first. */
    private Interval currentInterval() {
        LocalDateTime a = DateFields.read(fromField);
        LocalDateTime b = DateFields.read(toField);
        return a.isAfter(b) ? new Interval(b, a) : new Interval(a, b);
    }

    private void addInterval() {
        intervals.add(currentInterval());
        intervalsChanged();
    }

    private void removeSelected() {
        int[] rows = table.getSelectedRows();
        for (int i = rows.length - 1; i >= 0; i--) {
            intervals.remove(rows[i]);
        }
        intervalsChanged();
    }

    private void updateDifference() {
        Interval interval = currentInterval();
        difference.setText(TimeMath.humanDifference(interval.from(), interval.to()));
        differenceExact.setText(exact(interval.length()));
    }

    private void intervalsChanged() {
        tableModel.fireTableDataChanged();
        Duration sum = intervals.stream().map(Interval::length).reduce(Duration.ZERO, Duration::plus);
        total.setText(TimeMath.humanDuration(sum));
        totalExact.setText(exact(sum));
        updateButtons();
    }

    private void updateButtons() {
        removeButton.setEnabled(table.getSelectedRow() >= 0);
        clearButton.setEnabled(!intervals.isEmpty());
    }

    private static String exact(Duration d) {
        return String.format(Locale.ENGLISH, "= %,d h %02d min %02d s",
                d.toHours(), d.toMinutesPart(), d.toSecondsPart());
    }

    private class IntervalTable extends AbstractTableModel {

        private static final String[] COLUMNS = {"From", "To", "Difference"};

        @Override
        public int getRowCount() {
            return intervals.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Interval interval = intervals.get(row);
            return switch (column) {
                case 0 -> DATE.format(interval.from());
                case 1 -> DATE.format(interval.to());
                default -> TimeMath.humanDifference(interval.from(), interval.to());
            };
        }
    }
}
