package org.lemanoman;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/** Mode 2: click, type a time of day, and watch how much time is left until then. */
class TimerPanel extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final int BEEPS = 5;

    private final FittedText display = new FittedText(Font.BOLD, Theme.TEXT);
    private final FittedText status = new FittedText(Font.PLAIN, Theme.MUTED);
    private final JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 16));
    private final JButton stopButton = new JButton("Stop");
    private final Timer ticker = new Timer(100, e -> tick());
    private final TimerTray tray;
    private final Runnable onFinished;

    private ZonedDateTime target; // null while no timer is set
    private TimeEntry entry;      // null while nothing is being typed

    /** @param onFinished runs when the timer reaches zero */
    TimerPanel(TimerTray tray, Runnable onFinished) {
        super(new GridBagLayout());
        this.tray = tray;
        this.onFinished = onFinished;

        stopButton.addActionListener(e -> reset());
        controls.add(stopButton);
        controls.setPreferredSize(controls.getPreferredSize()); // keep the space while the button is hidden

        add(display, FittedText.row(0, 0.8));
        add(status, FittedText.row(1, 0.2));
        add(controls, FittedText.row(2, 0));

        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        controls.setCursor(Cursor.getDefaultCursor());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                entry = new TimeEntry();
                refresh();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                type(e.getKeyChar());
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!e.isTemporary()) {
                    cancelEntry();
                }
            }
        });
        refresh();
    }

    void setControlsVisible(boolean visible) {
        controls.setVisible(visible);
    }

    /** Drops a half-typed time, returning to the current timer. Returns false if nothing was being typed. */
    boolean cancelEntry() {
        if (entry == null) {
            return false;
        }
        entry = null;
        refresh();
        return true;
    }

    private void type(char c) {
        if (entry == null) {
            if (c < '0' || c > '9') {
                return;
            }
            entry = new TimeEntry();
        }
        if (c == '\b') {
            entry.backspace();
        } else if (c == '\n' && entry.isEmpty()) {
            entry = null;
        } else {
            entry.type(c);
        }
        if (entry != null && (entry.isComplete() || c == '\n')) {
            start(entry.toTime());
        } else {
            refresh();
        }
    }

    private void start(LocalTime time) {
        entry = null;
        target = TimeMath.nextOccurrence(ZonedDateTime.now(), time);
        ticker.start();
        refresh();
    }

    private void reset() {
        ticker.stop();
        target = null;
        tray.hide();
        refresh();
    }

    private void tick() {
        if (!timeLeft().isPositive()) {
            ticker.stop();
            tray.showFinished(finishedText());
            onFinished.run();
            beep();
        }
        refresh();
    }

    private String finishedText() {
        return "Time's up! It's " + TIME.format(target);
    }

    private Duration timeLeft() {
        return Duration.between(ZonedDateTime.now(), target);
    }

    /** Shows the current state: a time being typed, no timer, a running timer or a finished one. */
    private void refresh() {
        boolean running = ticker.isRunning();
        Duration left = running ? timeLeft() : Duration.ZERO;
        String countdown = TimeMath.countdown(left);
        if (running) {
            tray.showRunning(TimeMath.secondsLeft(left), countdown + " left until " + TIME.format(target));
        }

        if (entry != null) {
            show(entry.toString(), Theme.ACCENT, "Type the time, like 18:30");
        } else if (target == null) {
            show(new TimeEntry().toString(), Theme.MUTED, "Click and type a time");
        } else if (running) {
            boolean today = target.toLocalDate().equals(LocalDate.now());
            show(countdown, Theme.TEXT, "left until " + TIME.format(target) + (today ? " today" : " tomorrow"));
        } else {
            show(countdown, Theme.ACCENT, finishedText());
        }
        stopButton.setVisible(target != null);
        stopButton.setText(running ? "Stop" : "Clear");
    }

    private void show(String text, Color color, String statusText) {
        display.setForeground(color);
        display.setText(text);
        status.setText(statusText);
    }

    private static void beep() {
        int[] count = {0};
        Timer beeper = new Timer(700, null);
        beeper.setInitialDelay(0);
        beeper.addActionListener(e -> {
            Toolkit.getDefaultToolkit().beep();
            if (++count[0] == BEEPS) {
                beeper.stop();
            }
        });
        beeper.start();
    }
}
