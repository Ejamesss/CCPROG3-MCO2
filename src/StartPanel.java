import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Main menu screen displaying the title image with clickable overlays for
 * Start Shift, How to Play, Settings, and Clock Out. Falls back to drawn
 * buttons if MainMenu.jpg is not available.
 */
public class StartPanel extends BasePanel {
	// Menu image filename.
	public static final String IMAGE_FILE = "MainMenu.jpg";

	// Reference width of MainMenu.jpg used to scale button hitboxes.
	private static final int ART_WIDTH = 1920;

	// Button bounding boxes {x, y, width, height} on MainMenu.jpg.
	private static final int[][] BUTTON_AREAS = {
		{701, 529, 508, 111}, {705, 656, 507, 111}, {711, 784, 508, 111}, {706, 912, 508, 111}
	};

	// Part of the picture (title and buttons) that must stay visible, in picture pixels.
	private static final int SAFE_WIDTH = 1240;

	// Height of the picture that must stay visible, in picture pixels.
	private static final int SAFE_HEIGHT = 1010;

	// Vertical middle of the title and buttons, in picture pixels.
	private static final int CONTENT_MIDDLE = 527;

	// Loaded main menu image, or null if not found.
	private BufferedImage menuImage;

	// Canvas panel rendering the menu and holding button overlays.
	private JPanel menuArea;

	// Main menu buttons.
	private JButton[] buttons;

	/**
	 * Creates the start screen and loads MainMenu.jpg if present.
	 */
	public StartPanel() {
		super("Candy Courier", 2);
		setChromeVisible(false);
		setBorder(null);
		setLayout(new BorderLayout());
		menuImage = loadImage(IMAGE_FILE);

		String[] texts = {"Start Shift", "How to Play", "Settings", "Clock Out"};
		String[] commands = {GameView.CMD_START, GameView.CMD_HOW_TO_PLAY, GameView.CMD_SETTINGS, GameView.CMD_EXIT};
		Color[] colors = {BUTTON_STRONG, BUTTON, BUTTON_ALT, BUTTON_EXIT};
		buttons = new JButton[4];
		for (int i = 0; i < 4; i++) {
			buttons[i] = (menuImage != null) ? createArtButton(texts[i], commands[i])
					: createButton(texts[i], commands[i], colors[i]);
		}

		menuArea = new JPanel(null) {
			@Override
			protected void paintComponent(Graphics g) {
				paintMenu((Graphics2D) g);
			}

			@Override
			public void doLayout() {
				placeButtons();
			}
		};
		menuArea.setOpaque(false);
		for (int i = 0; i < 4; i++) {
			menuArea.add(buttons[i]);
		}
		add(menuArea);
	}

	/**
	 * Creates a transparent button overlay with hover/press highlight for the menu image.
	 *
	 * @param text    button label/tooltip
	 * @param command action command
	 * @return configured button
	 */
	private JButton createArtButton(String text, String command) {
		JButton button = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				if (getModel().isRollover() || getModel().isPressed()) {
					Graphics2D g2 = (Graphics2D) g.create();
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					g2.setColor(getModel().isPressed() ? new Color(90, 80, 110, 50) : new Color(255, 255, 255, 80));
					int arc = getHeight() / 2;
					g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
					g2.setColor(new Color(255, 255, 255, 200));
					g2.setStroke(new BasicStroke(2.5f));
					g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
					g2.dispose();
				}
			}
		};
		button.setActionCommand(command);
		button.setToolTipText(text);
		button.setContentAreaFilled(false);
		button.setBorderPainted(false);
		button.setFocusPainted(false);
		button.setOpaque(false);
		button.setRolloverEnabled(true);
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return button;
	}

	/**
	 * Computes where to draw the menu image: it fills the screen without distortion,
	 * but never so large that the title or buttons are cut off.
	 *
	 * @return {x, y, width, height} rectangle
	 */
	private int[] artBounds() {
		int w = menuArea.getWidth();
		int h = menuArea.getHeight();
		double cover = Math.max(w / (double) menuImage.getWidth(), h / (double) menuImage.getHeight());
		double safe = Math.min(w / (double) SAFE_WIDTH, h / (double) SAFE_HEIGHT);
		double scale = Math.min(cover, safe);
		int dw = (int) (menuImage.getWidth() * scale);
		int dh = (int) (menuImage.getHeight() * scale);
		int top = (h - dh) / 2;
		if (dh > h) {
			// trim evenly around the title and buttons, without leaving a gap at either edge
			top = Math.max(h - dh, Math.min(0, (int) (h / 2.0 - CONTENT_MIDDLE * scale)));
		}
		return new int[] {(w - dw) / 2, top, dw, dh};
	}

	/**
	 * Positions the menu buttons over the image or in a vertical stack if no image is loaded.
	 */
	private void placeButtons() {
		if (menuImage != null) {
			int[] art = artBounds();
			double scale = art[2] / (double) ART_WIDTH;
			for (int i = 0; i < 4; i++) {
				buttons[i].setBounds(art[0] + (int) (BUTTON_AREAS[i][0] * scale), art[1] + (int) (BUTTON_AREAS[i][1] * scale),
						(int) (BUTTON_AREAS[i][2] * scale), (int) (BUTTON_AREAS[i][3] * scale));
			}
		} else {
			int bw = Math.max(240, menuArea.getWidth() / 3);
			int bh = 56;
			int top = menuArea.getHeight() * 36 / 100;
			for (int i = 0; i < 4; i++) {
				buttons[i].setBounds((menuArea.getWidth() - bw) / 2, top + i * (bh + 16), bw, bh);
			}
		}
	}

	/**
	 * Renders the menu image or fallback title banner.
	 *
	 * @param g graphics context
	 */
	private void paintMenu(Graphics2D g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		if (menuImage != null) {
			int[] art = artBounds();
			g2.drawImage(menuImage, art[0], art[1], art[2], art[3], null);
		} else {
			int w = menuArea.getWidth();
			Font font = TITLE_FONT.deriveFont(Font.BOLD, 72f);
			FontMetrics fm = g2.getFontMetrics(font);
			int cloudW = Math.max(fm.stringWidth("COURIER"), fm.stringWidth("CANDY")) + 140;
			int cloudX = (w - cloudW) / 2;
			int cloudY = menuArea.getHeight() * 5 / 100;
			int cloudH = fm.getHeight() * 2 + 40;
			g2.setColor(new Color(255, 255, 255, 225));
			g2.fillRoundRect(cloudX, cloudY, cloudW, cloudH, 90, 90);
			g2.setColor(CARD_LINE);
			g2.setStroke(new BasicStroke(3f));
			g2.drawRoundRect(cloudX, cloudY, cloudW, cloudH, 90, 90);
			g2.setFont(font);
			g2.setColor(TITLE_COLOR);
			g2.drawString("CANDY", (w - fm.stringWidth("CANDY")) / 2, cloudY + 20 + fm.getAscent());
			g2.drawString("COURIER", (w - fm.stringWidth("COURIER")) / 2, cloudY + 20 + fm.getHeight() + fm.getAscent());
		}
		g2.dispose();
	}

	/**
	 * Returns true if the menu image was successfully loaded.
	 *
	 * @return true when using MainMenu.jpg
	 */
	public boolean isUsingMenuArt() {
		return menuImage != null;
	}

	/**
	 * Returns the label of the menu button at the given index.
	 *
	 * @param index button index (0 to 3)
	 * @return button text, or null if out of bounds
	 */
	public String getButtonText(int index) {
		String text = null;
		if (index >= 0 && index < buttons.length) {
			text = buttons[index].getText();
		}
		return text;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param listener action listener
	 */
	@Override
	public void setActionListener(ActionListener listener) {
		for (int i = 0; i < buttons.length; i++) {
			buttons[i].addActionListener(listener);
		}
	}
}
