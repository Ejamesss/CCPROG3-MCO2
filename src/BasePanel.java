import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

/**
 * Shared parent panel for all game screens. Provides the pastel candy theme,
 * screen header banner, bottom feedback message area, and layout helpers.
 */
public abstract class BasePanel extends JPanel {
	// Base background color.
	public static final Color BACKGROUND = new Color(244, 244, 247);

	// Primary action button color (peach).
	public static final Color BUTTON_STRONG = new Color(244, 199, 188);

	// Standard button color (mint).
	public static final Color BUTTON = new Color(196, 230, 214);

	// Secondary button color (lavender).
	public static final Color BUTTON_ALT = new Color(212, 192, 227);

	// Exit/quit button color (muted rose).
	public static final Color BUTTON_EXIT = new Color(224, 211, 217);

	// Heading text color.
	public static final Color TITLE_COLOR = new Color(96, 126, 168);

	// Body text color.
	public static final Color TEXT = new Color(84, 80, 96);

	// Border color for panel cards.
	public static final Color CARD_LINE = new Color(205, 200, 215);

	// Selected rounded font family name.
	private static final String ROUND_FONT = pickFont();

	// Screen title font.
	protected static final Font TITLE_FONT = new Font(ROUND_FONT, Font.BOLD, 34);

	// Body text font.
	protected static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);

	// Button label font.
	protected static final Font BUTTON_FONT = new Font(ROUND_FONT, Font.BOLD, 15);

	// Card section heading font.
	protected static final Font SECTION_FONT = new Font(ROUND_FONT, Font.BOLD, 14);

	// Cached rendered background image for the current window dimensions.
	private static BufferedImage backgroundCache;

	// Header title label.
	private JLabel titleLabel;

	// Container holding the header title.
	private JPanel titleHolder;

	// Text area for feedback and status messages.
	private JTextArea feedbackArea;

	// Scroll pane wrapping the feedback area.
	private JScrollPane feedbackScroll;

	/**
	 * Initializes the screen layout with a top title banner and bottom message box.
	 *
	 * @param title   screen title text
	 * @param boxRows visible row count for the message box
	 */
	public BasePanel(String title, int boxRows) {
		setLayout(new BorderLayout(10, 8));
		setOpaque(true);
		setBorder(BorderFactory.createEmptyBorder(6, 14, 12, 14));

		titleLabel = new JLabel(title.toUpperCase(), SwingConstants.CENTER) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				int textW = g2.getFontMetrics(getFont()).stringWidth(getText());
				int w = Math.min(getWidth() - 4, textW + 90);
				int x = (getWidth() - w) / 2;
				g2.setColor(new Color(255, 255, 255, 215));
				g2.fillRoundRect(x, 2, w, getHeight() - 5, 40, 40);
				g2.setColor(CARD_LINE);
				g2.setStroke(new BasicStroke(2f));
				g2.drawRoundRect(x, 2, w, getHeight() - 5, 40, 40);
				g2.dispose();
				super.paintComponent(g);
			}
		};
		titleLabel.setFont(TITLE_FONT);
		titleLabel.setForeground(TITLE_COLOR);
		titleLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
		titleHolder = createPlainPanel();
		titleHolder.setLayout(new BorderLayout());
		titleHolder.add(titleLabel, BorderLayout.CENTER);
		add(titleHolder, BorderLayout.NORTH);

		feedbackArea = new JTextArea(boxRows, 40);
		feedbackArea.setEditable(false);
		feedbackArea.setLineWrap(true);
		feedbackArea.setWrapStyleWord(true);
		feedbackArea.setFont(BODY_FONT);
		feedbackArea.setForeground(TEXT);
		feedbackArea.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		feedbackScroll = createCardScroll(feedbackArea, "Messages");
		add(feedbackScroll, BorderLayout.SOUTH);
	}

	/**
	 * Selects Arial Rounded MT Bold if installed, falling back to SansSerif.
	 *
	 * @return font family name
	 */
	private static String pickFont() {
		String chosen = "SansSerif";
		String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		for (int i = 0; i < families.length; i++) {
			if (families[i].equals("Arial Rounded MT Bold")) {
				chosen = families[i];
			}
		}
		return chosen;
	}

	/**
	 * Paints the cached pastel background image.
	 *
	 * @param g graphics context
	 */
	@Override
	protected void paintComponent(Graphics g) {
		g.drawImage(getBackgroundImage(getWidth(), getHeight()), 0, 0, null);
	}

	/**
	 * Returns the cached background image, regenerating it if panel dimensions changed.
	 *
	 * @param w panel width
	 * @param h panel height
	 * @return background image
	 */
	private static BufferedImage getBackgroundImage(int w, int h) {
		if (backgroundCache == null || backgroundCache.getWidth() != Math.max(1, w)
				|| backgroundCache.getHeight() != Math.max(1, h)) {
			backgroundCache = drawBackground(Math.max(1, w), Math.max(1, h));
		}
		return backgroundCache;
	}

	/**
	 * Renders the gradient pastel background with corner swirls and candy accents.
	 *
	 * @param w image width
	 * @param h image height
	 * @return rendered background image
	 */
	private static BufferedImage drawBackground(int w, int h) {
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setPaint(new GradientPaint(0, 0, new Color(247, 245, 246), w, h, new Color(240, 244, 246)));
		g.fillRect(0, 0, w, h);
		Color peach = new Color(246, 196, 178);
		Color mint = new Color(178, 226, 212);
		Color lavender = new Color(214, 200, 236);
		int r = Math.max(w, h) / 3;
		swirl(g, 0, 0, r, peach);
		swirl(g, 0, h, r, peach);
		swirl(g, w, 0, r, mint);
		swirl(g, w, h, r, mint);
		glow(g, w * 3 / 4, h / 2, r * 2 / 3, lavender);

		// fixed seed keeps background pattern consistent on resize
		Random rand = new Random(7);
		Color[] colors = {peach, mint, lavender, new Color(250, 214, 140), new Color(245, 170, 190),
			new Color(170, 205, 240)};
		for (int i = 0; i < 70; i++) {
			int x = rand.nextInt(w);
			int y = rand.nextInt(h);
			int s = 6 + rand.nextInt(10);
			Color c = colors[rand.nextInt(colors.length)];
			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 150));
			int kind = rand.nextInt(3);
			if (kind == 0) {
				g.fillOval(x, y, s, s);
			} else if (kind == 1) {
				g.fillRoundRect(x, y, s, s * 3 / 4, s / 2, s / 2);
			} else {
				g.fillArc(x, y, s, s, 0, 180);
				g.fillArc(x + s - 1, y, s, s, 0, 180);
				g.fillPolygon(new int[] {x, x + 2 * s - 1, x + s}, new int[] {y + s / 2, y + s / 2, y + s + s / 2}, 3);
			}
		}
		g.dispose();
		return img;
	}

	/**
	 * Draws a radial color glow with concentric arc rings.
	 *
	 * @param g     graphics context
	 * @param cx    center x
	 * @param cy    center y
	 * @param r     radius
	 * @param color glow color
	 */
	private static void swirl(Graphics2D g, int cx, int cy, int r, Color color) {
		glow(g, cx, cy, r, color);
		g.setStroke(new BasicStroke(5f));
		for (int i = 1; i <= 6; i++) {
			int rr = r * i / 7;
			g.setColor(new Color(255, 255, 255, 70));
			g.drawArc(cx - rr, cy - rr, 2 * rr, 2 * rr, i * 37, 250);
		}
	}

	/**
	 * Paints a soft circular radial gradient fading out to transparent.
	 *
	 * @param g     graphics context
	 * @param cx    center x
	 * @param cy    center y
	 * @param r     radius
	 * @param color base color
	 */
	private static void glow(Graphics2D g, int cx, int cy, int r, Color color) {
		Color clear = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
		Color strong = new Color(color.getRed(), color.getGreen(), color.getBlue(), 190);
		g.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), r, new float[] {0f, 1f},
				new Color[] {strong, clear}));
		g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
	}

	/**
	 * Updates the screen title text.
	 *
	 * @param title new title
	 */
	public void setTitleText(String title) {
		titleLabel.setText(title.toUpperCase());
	}

	/**
	 * Returns the current screen title text.
	 *
	 * @return uppercase title text
	 */
	public String getTitleText() {
		return titleLabel.getText();
	}

	/**
	 * Shows or hides the default header banner and feedback box.
	 *
	 * @param visible true to display them
	 */
	protected void setChromeVisible(boolean visible) {
		titleHolder.setVisible(visible);
		feedbackScroll.setVisible(visible);
	}

	/**
	 * Replaces the text in the feedback message box.
	 *
	 * @param text message to display
	 */
	public void setFeedback(String text) {
		feedbackArea.setText(text);
		feedbackArea.setCaretPosition(0);
	}

	/**
	 * Returns the current text in the feedback box.
	 *
	 * @return feedback text
	 */
	public String getFeedback() {
		return feedbackArea.getText();
	}

	/**
	 * Returns the underlying feedback text area for subclasses.
	 *
	 * @return feedback JTextArea
	 */
	protected JTextArea getFeedbackArea() {
		return feedbackArea;
	}

	/**
	 * Creates a styled CandyButton with the given label, command, and color.
	 *
	 * @param text    button label
	 * @param command action command
	 * @param color   fill color
	 * @return created button
	 */
	protected static JButton createButton(String text, String command, Color color) {
		return new CandyButton(text, command, color);
	}

	/**
	 * Creates a non-opaque JPanel so the painted background remains visible.
	 *
	 * @return transparent panel
	 */
	protected static JPanel createPlainPanel() {
		JPanel panel = new JPanel();
		panel.setOpaque(false);
		return panel;
	}

	/**
	 * Builds a rounded titled border used around panel sections.
	 *
	 * @param title section title
	 * @return compound titled border
	 */
	protected static Border createCardBorder(String title) {
		TitledBorder border = BorderFactory.createTitledBorder(new LineBorder(CARD_LINE, 2, true),
				" " + title + " ");
		border.setTitleFont(SECTION_FONT);
		border.setTitleColor(TITLE_COLOR);
		return BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(4, 6, 6, 6));
	}

	/**
	 * Creates a transparent panel with a rounded titled border.
	 *
	 * @param title section title
	 * @return bordered panel
	 */
	protected static JPanel createSection(String title) {
		JPanel panel = createPlainPanel();
		panel.setBorder(createCardBorder(title));
		return panel;
	}

	/**
	 * Wraps a component in a white-viewport scroll pane with a titled card border.
	 *
	 * @param content component to scroll
	 * @param title   card heading
	 * @return configured scroll pane
	 */
	protected static JScrollPane createCardScroll(JComponent content, String title) {
		JScrollPane scroll = new JScrollPane(content);
		scroll.setOpaque(false);
		scroll.getViewport().setBackground(Color.WHITE);
		scroll.setBorder(createCardBorder(title));
		return scroll;
	}

	/**
	 * Anchors a control panel to the top-right side of the screen.
	 *
	 * @param controls side control panel
	 */
	protected void addSideControls(JPanel controls) {
		JPanel wrapper = createPlainPanel();
		wrapper.setLayout(new BorderLayout());
		wrapper.add(controls, BorderLayout.NORTH);
		add(wrapper, BorderLayout.EAST);
	}

	/**
	 * Registers an ActionListener on all interactive controls in this panel.
	 *
	 * @param listener action listener to attach
	 */
	public abstract void setActionListener(ActionListener listener);
}
