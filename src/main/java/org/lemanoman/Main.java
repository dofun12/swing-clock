package org.lemanoman;

import javax.swing.SwingUtilities;
import java.util.prefs.Preferences;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            ClockSettings settings = new ClockSettings(Preferences.userNodeForPackage(Main.class));
            new MainWindow(settings).setVisible(true);
        });
    }
}
