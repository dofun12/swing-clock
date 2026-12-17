package org.lemanoman;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Lets the user choose the clock's locale and time pattern. Changes apply immediately. */
class SettingsPanel extends JPanel {

    private static final String[] PATTERN_PRESETS = {"HH:mm", "HH:mm:ss", "hh:mm a", "h:mm:ss a", "HH'h'mm"};

    private record LocaleOption(Locale locale, String name) {
        LocaleOption(Locale locale) {
            this(locale, locale.getDisplayName(Locale.ENGLISH) + "  -  " + locale.getDisplayName(locale));
        }

        boolean matches(String search) {
            return name.toLowerCase(Locale.ROOT).contains(search)
                    || locale.toLanguageTag().toLowerCase(Locale.ROOT).contains(search);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private final ClockSettings settings;
    private final List<LocaleOption> allLocales = Arrays.stream(Locale.getAvailableLocales())
            .filter(locale -> !locale.getLanguage().isEmpty())
            .map(LocaleOption::new)
            .sorted(Comparator.comparing(LocaleOption::name))
            .toList();

    private final JComboBox<String> patternField = new JComboBox<>(PATTERN_PRESETS);
    private final JLabel patternHelp = Theme.label(" ", 14f, Theme.MUTED);
    private final JTextField searchField = new JTextField();
    private final JList<LocaleOption> localeList = new JList<>();
    private final JLabel preview = Theme.label(" ", 22f, Theme.ACCENT);

    SettingsPanel(ClockSettings settings) {
        super(new GridBagLayout());
        this.settings = settings;
        setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));

        patternField.setEditable(true);
        patternField.setSelectedItem(settings.timePattern());
        JTextComponent patternEditor = (JTextComponent) patternField.getEditor().getEditorComponent();
        onEdit(patternEditor, () -> applyPattern(patternEditor.getText()));

        localeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        localeList.addListSelectionListener(e -> {
            LocaleOption selected = localeList.getSelectedValue();
            if (!e.getValueIsAdjusting() && selected != null) {
                settings.setLocale(selected.locale());
            }
        });
        onEdit(searchField, this::filterLocales);

        addRow(0, "Time pattern", patternField, 0);
        addRow(1, "", patternHelp, 0);
        addRow(2, "Search locale", searchField, 0);
        addRow(3, "Locale", new JScrollPane(localeList), 1);
        addRow(4, "Preview", preview, 0);

        applyPattern(settings.timePattern());
        filterLocales();
        updatePreview();
        settings.onChange(this::updatePreview);
        new Timer(250, e -> updatePreview()).start();
    }

    private void addRow(int row, String name, JComponent field, double heightShare) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(6, 0, 6, 16);
        c.anchor = GridBagConstraints.NORTHWEST;
        add(Theme.label(name, 15f, Theme.TEXT), c);

        c.gridx = 1;
        c.weightx = 1;
        c.weighty = heightShare;
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.BOTH;
        add(field, c);
    }

    private void applyPattern(String pattern) {
        if (ClockSettings.isValidTimePattern(pattern)) {
            settings.setTimePattern(pattern);
            patternHelp.setForeground(Theme.MUTED);
            patternHelp.setText("HH = 24-hour, hh = 12-hour, mm = minutes, ss = seconds, a = AM/PM, 'text' = fixed text");
        } else {
            patternHelp.setForeground(Theme.ERROR);
            patternHelp.setText("Not a valid time pattern. The clock keeps using " + settings.timePattern());
        }
    }

    private void filterLocales() {
        String search = searchField.getText().strip().toLowerCase(Locale.ROOT);
        LocaleOption[] matches = allLocales.stream()
                .filter(option -> option.matches(search))
                .toArray(LocaleOption[]::new);
        localeList.setListData(matches);
        for (int i = 0; i < matches.length; i++) {
            if (matches[i].locale().equals(settings.locale())) {
                localeList.setSelectedIndex(i);
                localeList.ensureIndexIsVisible(i);
            }
        }
    }

    private void updatePreview() {
        LocalDateTime now = LocalDateTime.now();
        preview.setText(settings.timeFormatter().format(now)
                + "  |  " + settings.weekdayFormatter().format(now)
                + "  |  " + settings.dateFormatter().format(now));
    }

    private static void onEdit(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // only style changes, which plain text fields do not have
            }
        });
    }
}
