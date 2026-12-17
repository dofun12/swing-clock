package org.lemanoman;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;

/** One centered line of text, drawn as large as the component allows. */
class FittedText extends JComponent {

    private final int style;
    private String text = "";

    FittedText(int style, Color color) {
        this.style = style;
        setForeground(color);
        setPreferredSize(new Dimension(0, 0));
    }

    void setText(String newText) {
        if (!newText.equals(text)) {
            text = newText;
            repaint();
        }
    }

    /** Constraints for stacking lines so that each gets {@code share} of the free height. */
    static GridBagConstraints row(int row, double share) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.weightx = 1;
        c.weighty = share;
        c.fill = GridBagConstraints.BOTH;
        return c;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (text.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getForeground());
        drawFitted(g2, new Font(Font.SANS_SERIF, style, 100), text,
                new Rectangle2D.Double(getWidth() * 0.05, getHeight() * 0.1, getWidth() * 0.9, getHeight() * 0.8));
        g2.dispose();
    }

    /** Draws the text centered in the area, as large as fits. The size of the font does not matter. */
    static void drawFitted(Graphics2D g, Font font, String text, Rectangle2D area) {
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        // Measure with every digit (or _ for a missing one) as 0, so the text does not shift or resize as they change.
        Rectangle2D box = font.createGlyphVector(g.getFontRenderContext(), text.replaceAll("[\\d_]", "0"))
                .getVisualBounds();
        double scale = Math.min(area.getWidth() / box.getWidth(), area.getHeight() / box.getHeight());
        g.setFont(font.deriveFont((float) (font.getSize2D() * scale)));
        g.drawString(text,
                (float) (area.getCenterX() - box.getCenterX() * scale),
                (float) (area.getCenterY() - box.getCenterY() * scale));
    }
}
