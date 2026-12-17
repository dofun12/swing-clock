package org.lemanoman;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Shows the timer in the notification area of the taskbar, with the time left drawn on the icon.
 * The icon exists only while a timer is set. Does nothing on systems without a notification area.
 */
class TimerTray {

    private static final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 100);

    private final Runnable onClick;
    private TrayIcon icon; // null while not in the tray
    private List<String> shownLines = List.of();

    TimerTray(Runnable onClick) {
        this.onClick = onClick;
    }

    void showRunning(long secondsLeft, String tooltip) {
        show(iconLines(secondsLeft), secondsLeft < 60 ? Theme.ACCENT : Theme.TEXT, tooltip);
    }

    void showFinished(String message) {
        show(List.of("!"), Theme.ACCENT, message);
        if (icon != null) {
            icon.displayMessage("Swing Clock", message, TrayIcon.MessageType.INFO);
        }
    }

    void hide() {
        if (icon != null) {
            SystemTray.getSystemTray().remove(icon);
            icon = null;
            shownLines = List.of();
        }
    }

    /** What fits on a tiny icon: hours over minutes, then only minutes, then only seconds. */
    static List<String> iconLines(long secondsLeft) {
        if (secondsLeft >= 3600) {
            return List.of(secondsLeft / 3600 + "h", "%02d".formatted(secondsLeft / 60 % 60));
        }
        return List.of(String.valueOf(secondsLeft >= 60 ? secondsLeft / 60 : secondsLeft));
    }

    private void show(List<String> lines, Color color, String tooltip) {
        if (icon == null) {
            if (!SystemTray.isSupported()) {
                return;
            }
            addIcon(draw(lines, color, iconSize()));
        } else if (!lines.equals(shownLines)) {
            icon.setImage(draw(lines, color, iconSize()));
        }
        shownLines = lines;
        if (icon != null && !tooltip.equals(icon.getToolTip())) {
            icon.setToolTip(tooltip);
        }
    }

    private void addIcon(BufferedImage image) {
        TrayIcon newIcon = new TrayIcon(image);
        newIcon.setImageAutoSize(true);
        newIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });
        newIcon.addActionListener(e -> onClick.run()); // clicking the notification
        try {
            SystemTray.getSystemTray().add(newIcon);
            icon = newIcon;
        } catch (AWTException e) {
            // The taskbar is not available right now; the next update tries again.
        }
    }

    /** The size in real pixels, so that the text stays sharp when Windows scales the display. */
    private static int iconSize() {
        double scale = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .getDefaultConfiguration().getDefaultTransform().getScaleX();
        return (int) Math.round(SystemTray.getSystemTray().getTrayIconSize().width * scale);
    }

    /** Text on a dark tile, readable on both light and dark taskbars. */
    static BufferedImage draw(List<String> lines, Color color, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.BACKGROUND);
        g.fillRoundRect(0, 0, size, size, size / 4, size / 4);
        g.setColor(color);
        double gap = size / 16.0;
        double lineHeight = (size - gap * (lines.size() + 1)) / lines.size();
        for (int i = 0; i < lines.size(); i++) {
            double y = gap + i * (lineHeight + gap);
            FittedText.drawFitted(g, FONT, lines.get(i),
                    new Rectangle2D.Double(gap, y, size - 2 * gap, lineHeight));
        }
        g.dispose();
        return image;
    }
}
