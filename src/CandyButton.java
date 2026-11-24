import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.JButton;

/**
 * Custom rounded button styled with pastel fill colors, darker borders,
 * and hover/press visual feedback.
 */
public class CandyButton extends JButton {
	// Base fill color of this button.
	private Color fill;

	/**
	 * Creates a styled button with the given label, action command, and color.
	 *
	 * @param text    button label
	 * @param command action command sent on click
	 * @param fill    base fill color
	 */
	public CandyButton(String text, String command, Color fill) {
		super(text);
		this.fill = fill;
		setActionCommand(command);
		setFont(BasePanel.BUTTON_FONT);
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setOpaque(false);
		setRolloverEnabled(true);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setPreferredSize(new Dimension(190, 42));
	}

	/**
	 * Updates the button's fill color and triggers a repaint.
	 *
	 * @param fill new fill color
	 */
	public void setFill(Color fill) {
		this.fill = fill;
		repaint();
	}

	/**
	 * Returns the current fill color.
	 *
	 * @return fill color
	 */
	public Color getFill() {
		return fill;
	}

	/**
	 * Paints the rounded button shape and centered uppercase text.
	 *
	 * @param g graphics context
	 */
	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		paintCandy(g2, this, fill, false);
		g2.setFont(getFont());
		String text = getText().toUpperCase();
		FontMetrics fm = g2.getFontMetrics();
		int tx = (getWidth() - fm.stringWidth(text)) / 2;
		int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
		g2.setColor(isEnabled() ? textColor(fill) : new Color(150, 150, 155));
		g2.drawString(text, tx, ty);
		g2.dispose();
	}

	/**
	 * Draws the rounded pastel button body, highlight, and border for any AbstractButton.
	 *
	 * @param g2       graphics context
	 * @param b        target button
	 * @param color    base fill color
	 * @param selected true to draw with pressed/selected emphasis
	 */
	public static void paintCandy(Graphics2D g2, AbstractButton b, Color color, boolean selected) {
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		int w = b.getWidth();
		int h = b.getHeight();
		int arc = Math.min(h, 22);
		Color body = color;
		if (!b.isEnabled()) {
			body = mix(color, new Color(235, 235, 238), 0.65);
		} else if (b.getModel().isPressed() || selected) {
			body = mix(color, outlineColor(color), 0.35);
		} else if (b.getModel().isRollover()) {
			body = mix(color, Color.WHITE, 0.3);
		}
		g2.setColor(new Color(0, 0, 0, 22));
		g2.fillRoundRect(2, 3, w - 4, h - 4, arc, arc);
		g2.setColor(body);
		g2.fillRoundRect(1, 1, w - 3, h - 4, arc, arc);
		g2.setColor(new Color(255, 255, 255, b.isEnabled() ? 70 : 30));
		g2.fillRoundRect(4, 3, w - 9, (h - 6) / 2, arc, arc);
		g2.setColor(b.isEnabled() ? outlineColor(color) : new Color(200, 200, 205));
		g2.setStroke(new BasicStroke(selected ? 3.5f : 2f));
		g2.drawRoundRect(1, 1, w - 3, h - 4, arc, arc);
	}

	/**
	 * Derives a darker border color from a fill color.
	 *
	 * @param c base color
	 * @return outline color
	 */
	public static Color outlineColor(Color c) {
		return shade(c, 1.35f, 0.72f);
	}

	/**
	 * Derives a high-contrast text color from a fill color.
	 *
	 * @param c base color
	 * @return text color
	 */
	public static Color textColor(Color c) {
		return shade(c, 1.7f, 0.52f);
	}

	/**
	 * Adjusts saturation and brightness of a color while keeping its hue.
	 *
	 * @param c          source color
	 * @param saturation saturation factor
	 * @param brightness brightness factor
	 * @return adjusted color
	 */
	private static Color shade(Color c, float saturation, float brightness) {
		float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
		return Color.getHSBColor(hsb[0], Math.min(1f, hsb[1] * saturation), hsb[2] * brightness);
	}

	/**
	 * Linearly blends two colors by the given weight.
	 *
	 * @param a      first color
	 * @param b      second color
	 * @param amount blend factor from 0.0 to 1.0
	 * @return blended color
	 */
	public static Color mix(Color a, Color b, double amount) {
		return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * amount),
				(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * amount),
				(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * amount));
	}
}
