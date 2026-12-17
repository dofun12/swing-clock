package org.lemanoman;

import javax.swing.JLabel;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.awt.Color;
import java.awt.Font;

/** Colors shared by the three modes, plus a dark variant of the built-in Nimbus look and feel. */
final class Theme {

    static final Color BACKGROUND = new Color(0x14171C);
    static final Color TEXT = new Color(0xECEFF4);
    static final Color MUTED = new Color(0x9AA4B2);
    static final Color ACCENT = new Color(0xFFB454);
    static final Color ERROR = new Color(0xFF7B72);

    private Theme() {
    }

    static void install() {
        UIManager.put("control", BACKGROUND);
        UIManager.put("info", new Color(0x2A303A));
        UIManager.put("nimbusBase", new Color(0x1B2330));
        UIManager.put("nimbusBlueGrey", new Color(0x3A4250));
        UIManager.put("nimbusLightBackground", new Color(0x1E232B));
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", new Color(0x3D5A80));
        UIManager.put("nimbusSelectedText", Color.WHITE);
        UIManager.put("nimbusDisabledText", new Color(0x6B7482));
        UIManager.put("text", TEXT);
        for (String state : new String[]{"Selected", "Focused+Selected", "MouseOver+Selected",
                "Focused+MouseOver+Selected", "Pressed+Selected", "Focused+Pressed+Selected"}) {
            UIManager.put("ToggleButton[" + state + "].textForeground", ACCENT);
        }
        UIManager.put("defaultFont", new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
            // Nimbus overrides these keys when it loads, so they have to be set afterwards.
            UIDefaults nimbus = UIManager.getLookAndFeelDefaults();
            nimbus.put("Button[Disabled].textForeground", MUTED);
            nimbus.put("List[Selected].textForeground", Color.WHITE);
            nimbus.put("Table[Enabled+Selected].textForeground", Color.WHITE);
        } catch (UnsupportedLookAndFeelException e) {
            throw new IllegalStateException("Nimbus ships with every desktop JDK", e);
        }
    }

    static JLabel label(String text, float size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(size));
        label.setForeground(color);
        return label;
    }
}
