package org.lemanoman;

import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.IntStream;

/** The application window: a bar to switch between the modes, and a borderless fullscreen. */
class MainWindow extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel navigation = new JPanel(new BorderLayout());
    private final JPanel modeButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final ButtonGroup modes = new ButtonGroup();
    private final TimerPanel timerPanel;

    private boolean fullscreen;
    private Rectangle windowedBounds;
    private int windowedState;

    MainWindow(ClockSettings settings) {
        super("Swing Clock");
        setIconImages(loadIcons());

        ClockPanel clockPanel = new ClockPanel(settings);
        JToggleButton clockButton = addMode("Clock", clockPanel);
        JToggleButton timerButton = new JToggleButton();
        Runnable openTimer = () -> {
            timerButton.doClick();
            setExtendedState(getExtendedState() & ~ICONIFIED);
            toFront();
        };
        timerPanel = new TimerPanel(new TimerTray(openTimer), openTimer);
        addMode("Timer", timerPanel, timerButton);
        addMode("Calculator", new CalculatorPanel());
        addMode("Settings", new SettingsPanel(settings));
        clockButton.setSelected(true);

        JButton fullscreenButton = new JButton("Fullscreen (F11)");
        fullscreenButton.setToolTipText("Press F11 or Esc to leave fullscreen");
        fullscreenButton.addActionListener(e -> toggleFullscreen());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        right.add(fullscreenButton);
        navigation.add(modeButtons, BorderLayout.WEST);
        navigation.add(right, BorderLayout.EAST);

        MouseAdapter doubleClick = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    toggleFullscreen();
                }
            }
        };
        clockPanel.addMouseListener(doubleClick);
        // A dispatcher, because in fullscreen the clock has no focusable component to hold key bindings.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this::handleKey);

        add(navigation, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 520));
        setSize(1000, 640);
        setLocationRelativeTo(null);
    }

    /** The icon in several sizes, so that the system can pick the sharpest one for each place. */
    private static List<Image> loadIcons() {
        return IntStream.of(16, 24, 32, 48, 64, 256)
                .mapToObj(size -> new ImageIcon(MainWindow.class.getResource("icons/icon-" + size + ".png")).getImage())
                .toList();
    }

    private JToggleButton addMode(String name, JPanel panel) {
        return addMode(name, panel, new JToggleButton());
    }

    private JToggleButton addMode(String name, JPanel panel, JToggleButton button) {
        button.setText(name);
        button.addActionListener(e -> cards.show(content, name));
        modes.add(button);
        modeButtons.add(button);
        content.add(panel, name);
        return button;
    }

    private boolean handleKey(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED) {
            return false;
        }
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE && timerPanel.cancelEntry()) {
            return true;
        }
        boolean toggle = e.getKeyCode() == KeyEvent.VK_F11
                || e.getKeyCode() == KeyEvent.VK_ESCAPE && fullscreen;
        if (toggle) {
            toggleFullscreen();
        }
        return toggle;
    }

    void toggleFullscreen() {
        if (!fullscreen) {
            windowedState = getExtendedState();
            windowedBounds = getBounds();
        }
        fullscreen = !fullscreen;
        // The monitor the window is on, read before dispose().
        Rectangle screen = getGraphicsConfiguration().getBounds();

        dispose(); // the title bar can only be changed while the window is not displayable
        setUndecorated(fullscreen);
        navigation.setVisible(!fullscreen);
        timerPanel.setControlsVisible(!fullscreen);
        if (fullscreen) {
            setExtendedState(NORMAL);
            setBounds(screen);
        } else {
            setBounds(windowedBounds);
            setExtendedState(windowedState);
        }
        setVisible(true);
    }
}
