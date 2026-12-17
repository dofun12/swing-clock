package org.lemanoman;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.time.LocalDateTime;

/** Mode 1: the time, weekday and date, filling the whole window. */
class ClockPanel extends JPanel {

    private final ClockSettings settings;
    private final FittedText time = new FittedText(Font.BOLD, Theme.TEXT);
    private final FittedText weekday = new FittedText(Font.PLAIN, Theme.ACCENT);
    private final FittedText date = new FittedText(Font.PLAIN, Theme.MUTED);

    ClockPanel(ClockSettings settings) {
        super(new GridBagLayout());
        this.settings = settings;
        setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
        add(time, FittedText.row(0, 0.68));
        add(weekday, FittedText.row(1, 0.18));
        add(date, FittedText.row(2, 0.14));
        update();
        settings.onChange(this::update);
        new Timer(250, e -> update()).start();
    }

    private void update() {
        LocalDateTime now = LocalDateTime.now();
        time.setText(settings.timeFormatter().format(now));
        weekday.setText(settings.weekdayFormatter().format(now));
        date.setText(settings.dateFormatter().format(now));
    }
}
