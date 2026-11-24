import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * Main gameplay screen displaying the world grid, courier status panel,
 * directional travel pad (plus keyboard movement bindings), menu actions,
 * and a scrolling activity log.
 */
public class WorldPanel extends BasePanel {
	// Background color for empty map tiles.
	private static final Color EMPTY_TILE = new Color(255, 255, 255, 170);

	// Background color for the home tile.
	private static final Color HOME_TILE = new Color(250, 224, 150);

	// Background color for factory tiles.
	private static final Color FACTORY_TILE = new Color(178, 212, 238);

	// Background color for undelivered house tiles.
	private static final Color HOUSE_TILE = new Color(244, 196, 186);

	// Background color for delivered house tiles.
	private static final Color DELIVERED_TILE = new Color(190, 228, 204);

	// Highlight border color for the player's current tile.
	private static final Color PLAYER_BORDER = new Color(96, 126, 168);

	// Grid container for map tiles.
	private JPanel mapPanel;

	// Map tile labels indexed by [row][col].
	private JLabel[][] tiles;

	// Courier status readout labels.
	private JLabel[] statusLabels;

	// Toggle button for entering and exiting travel mode.
	private JButton travelButton;

	// Button to interact with the building on the player's current tile.
	private JButton visitButton;

	// Cardinal movement buttons (up, down, left, right).
	private JButton[] straightButtons;

	// Diagonal movement buttons.
	private JButton[] diagonalButtons;

	// Menu action buttons (search, orders, inventory, player info, quit).
	private JButton[] menuButtons;

	/**
	 * Initializes the world map panel, side controls, and keyboard bindings.
	 */
	public WorldPanel() {
		super("World Map", 5);
		tiles = new JLabel[0][0];

		mapPanel = createPlainPanel();
		mapPanel.setPreferredSize(new Dimension(600, 600));
		JLabel legend = new JLabel("YOU = you    HOME = your home    F# = factory    "
				+ "#X = house waiting for candy    xX = delivered house", SwingConstants.CENTER);
		legend.setFont(new Font("SansSerif", Font.PLAIN, 12));
		legend.setForeground(TEXT);
		JPanel mapArea = createPlainPanel();
		mapArea.setLayout(new BorderLayout(5, 5));
		mapArea.setBorder(createCardBorder("World"));
		mapArea.add(mapPanel, BorderLayout.CENTER);
		mapArea.add(legend, BorderLayout.SOUTH);
		add(mapArea, BorderLayout.CENTER);

		JPanel side = createPlainPanel();
		side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
		side.add(buildStatusPanel());
		side.add(buildTravelPanel());
		side.add(buildMenuPanel());
		add(side, BorderLayout.EAST);

		bindKey("UP", straightButtons[0]);
		bindKey("W", straightButtons[0]);
		bindKey("DOWN", straightButtons[1]);
		bindKey("S", straightButtons[1]);
		bindKey("LEFT", straightButtons[2]);
		bindKey("A", straightButtons[2]);
		bindKey("RIGHT", straightButtons[3]);
		bindKey("D", straightButtons[3]);
	}

	/**
	 * Builds the courier stats panel.
	 *
	 * @return status panel
	 */
	private JPanel buildStatusPanel() {
		JPanel panel = createPlainPanel();
		panel.setLayout(new GridLayout(4, 2, 8, 2));
		panel.setBorder(createCardBorder("Courier"));
		statusLabels = new JLabel[8];
		for (int i = 0; i < statusLabels.length; i++) {
			statusLabels[i] = new JLabel(" ");
			statusLabels[i].setFont(BODY_FONT);
			statusLabels[i].setForeground(TEXT);
			panel.add(statusLabels[i]);
		}
		return panel;
	}

	/**
	 * Builds the travel toggle and 3x3 directional movement pad.
	 *
	 * @return travel panel
	 */
	private JPanel buildTravelPanel() {
		JPanel panel = createPlainPanel();
		panel.setLayout(new BorderLayout(5, 5));
		panel.setBorder(createCardBorder("Travel"));

		travelButton = createButton("Travel", GameView.CMD_TRAVEL, BUTTON_STRONG);
		panel.add(travelButton, BorderLayout.NORTH);

		straightButtons = new JButton[] {
			createPadButton("Up", GameView.CMD_MOVE_UP, BUTTON),
			createPadButton("Down", GameView.CMD_MOVE_DOWN, BUTTON),
			createPadButton("Left", GameView.CMD_MOVE_LEFT, BUTTON),
			createPadButton("Right", GameView.CMD_MOVE_RIGHT, BUTTON)
		};
		diagonalButtons = new JButton[] {
			createPadButton("Up-Left", GameView.CMD_MOVE_UP_LEFT, BUTTON_ALT),
			createPadButton("Up-Right", GameView.CMD_MOVE_UP_RIGHT, BUTTON_ALT),
			createPadButton("Down-Left", GameView.CMD_MOVE_DOWN_LEFT, BUTTON_ALT),
			createPadButton("Down-Right", GameView.CMD_MOVE_DOWN_RIGHT, BUTTON_ALT)
		};
		visitButton = createPadButton("Visit", GameView.CMD_VISIT, BUTTON_STRONG);

		JPanel pad = createPlainPanel();
		pad.setLayout(new GridLayout(3, 3, 3, 3));
		pad.add(diagonalButtons[0]);
		pad.add(straightButtons[0]);
		pad.add(diagonalButtons[1]);
		pad.add(straightButtons[2]);
		pad.add(visitButton);
		pad.add(straightButtons[3]);
		pad.add(diagonalButtons[2]);
		pad.add(straightButtons[1]);
		pad.add(diagonalButtons[3]);
		panel.add(pad, BorderLayout.CENTER);
		return panel;
	}

	/**
	 * Builds the vertical menu button group.
	 *
	 * @return menu panel
	 */
	private JPanel buildMenuPanel() {
		JPanel panel = createPlainPanel();
		panel.setLayout(new GridLayout(5, 1, 4, 4));
		panel.setBorder(createCardBorder("Menu"));
		menuButtons = new JButton[] {
			createButton("Search Candies", GameView.CMD_SEARCH, BUTTON),
			createButton("View Orders", GameView.CMD_ORDERS, BUTTON),
			createButton("View Inventory", GameView.CMD_INVENTORY, BUTTON_ALT),
			createButton("View Player Info", GameView.CMD_PLAYER_INFO, BUTTON_ALT),
			createButton("Quit Game", GameView.CMD_QUIT, BUTTON_EXIT)
		};
		for (int i = 0; i < menuButtons.length; i++) {
			panel.add(menuButtons[i]);
		}
		return panel;
	}

	/**
	 * Creates a compact button sized for the directional pad.
	 *
	 * @param text    button label
	 * @param command action command
	 * @param color   fill color
	 * @return pad button
	 */
	private JButton createPadButton(String text, String command, Color color) {
		JButton button = createButton(text, command, color);
		button.setFont(BUTTON_FONT.deriveFont(10.5f));
		button.setPreferredSize(new Dimension(92, 40));
		return button;
	}

	/**
	 * Binds a keyboard key stroke to click the given button while it is active.
	 *
	 * @param key    key stroke name
	 * @param button button to trigger
	 */
	private void bindKey(String key, final JButton button) {
		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
		getActionMap().put(key, new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (button.isEnabled() && button.isShowing()) {
					button.doClick();
				}
			}
		});
	}

	/**
	 * Updates the world map tiles and highlights the player's position.
	 *
	 * @param labels    2D array of tile labels indexed by [row][col]
	 * @param playerRow player's current row
	 * @param playerCol player's current column
	 */
	public void setMap(String[][] labels, int playerRow, int playerCol) {
		int size = labels.length;
		if (tiles.length != size) {
			rebuildMap(size);
		}
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				JLabel tile = tiles[row][col];
				String label = labels[row][col];
				tile.setBackground(tileColor(label));
				boolean here = row == playerRow && col == playerCol;
				tile.putClientProperty("player", here);
				if (here) {
					tile.setText(label.isEmpty() ? "YOU" : "<html><center>YOU<br>" + label + "</center></html>");
				} else {
					tile.setText(label);
				}
				tile.repaint();
			}
		}
	}

	/**
	 * Reconstructs the map grid when the world size changes.
	 *
	 * @param size map side length
	 */
	private void rebuildMap(int size) {
		mapPanel.removeAll();
		mapPanel.setLayout(new GridLayout(size + 1, size + 1, 2, 2));
		tiles = new JLabel[size][size];
		Font tileFont = BUTTON_FONT.deriveFont(size > 11 ? 10f : 12.5f);
		mapPanel.add(new JLabel(""));
		for (int col = 0; col < size; col++) {
			mapPanel.add(createIndexLabel(col));
		}
		for (int row = 0; row < size; row++) {
			mapPanel.add(createIndexLabel(row));
			for (int col = 0; col < size; col++) {
				JLabel tile = new JLabel("", SwingConstants.CENTER) {
					@Override
					protected void paintComponent(Graphics g) {
						Graphics2D g2 = (Graphics2D) g.create();
						g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
						int arc = Math.min(getWidth(), getHeight()) / 3;
						g2.setColor(getBackground());
						g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
						boolean here = Boolean.TRUE.equals(getClientProperty("player"));
						g2.setColor(here ? PLAYER_BORDER : CARD_LINE);
						g2.setStroke(new BasicStroke(here ? 3.5f : 1.2f));
						g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, arc, arc);
						g2.dispose();
						super.paintComponent(g);
					}
				};
				tile.setOpaque(false);
				tile.setFont(tileFont);
				tile.setForeground(TEXT);
				tiles[row][col] = tile;
				mapPanel.add(tile);
			}
		}
		mapPanel.revalidate();
		mapPanel.repaint();
	}

	/**
	 * Creates a row or column header index label for the map grid.
	 *
	 * @param index coordinate number
	 * @return index label
	 */
	private JLabel createIndexLabel(int index) {
		JLabel label = new JLabel(String.valueOf(index), SwingConstants.CENTER);
		label.setFont(new Font("SansSerif", Font.PLAIN, 11));
		label.setForeground(Color.GRAY);
		return label;
	}

	/**
	 * Returns the tile fill color corresponding to a map label.
	 *
	 * @param label tile label
	 * @return background color
	 */
	private Color tileColor(String label) {
		Color color = EMPTY_TILE;
		if (label.equals("HOME")) {
			color = HOME_TILE;
		} else if (label.startsWith("F")) {
			color = FACTORY_TILE;
		} else if (label.startsWith("#")) {
			color = HOUSE_TILE;
		} else if (label.startsWith("x")) {
			color = DELIVERED_TILE;
		}
		return color;
	}

	/**
	 * Updates the courier status readout and screen header.
	 *
	 * @param name     courier name
	 * @param day      day number
	 * @param stars    star rank
	 * @param xp       total XP
	 * @param xpToNext XP remaining for next rank, or negative at max rank
	 * @param steps    total steps taken
	 * @param used     current inventory count
	 * @param capacity maximum inventory capacity
	 * @param position formatted map position
	 */
	public void setStatus(String name, int day, int stars, int xp, int xpToNext, int steps,
			int used, int capacity, String position) {
		statusLabels[0].setText("Name: " + name);
		statusLabels[1].setText("Day: " + day);
		statusLabels[2].setText("Rank: " + stars + "-star");
		statusLabels[3].setText("Total XP: " + xp);
		statusLabels[4].setText("XP to next: " + (xpToNext < 0 ? "-" : String.valueOf(xpToNext)));
		statusLabels[5].setText("Steps: " + steps);
		statusLabels[6].setText("Inventory: " + used + "/" + capacity);
		statusLabels[7].setText("At " + position);
		setTitleText("Day " + day + "  -  World Map");
	}

	/**
	 * Enables either the travel controls or the menu buttons depending on travel mode.
	 *
	 * @param traveling       true if travel mode is active
	 * @param diagonalAllowed true if diagonal movement is unlocked
	 */
	public void setTravelMode(boolean traveling, boolean diagonalAllowed) {
		travelButton.setText(traveling ? "Exit Travel Mode" : "Travel");
		for (int i = 0; i < straightButtons.length; i++) {
			straightButtons[i].setEnabled(traveling);
		}
		for (int i = 0; i < diagonalButtons.length; i++) {
			diagonalButtons[i].setEnabled(traveling && diagonalAllowed);
			diagonalButtons[i].setToolTipText(diagonalAllowed ? null : "Unlocks at 3-star rank");
		}
		for (int i = 0; i < menuButtons.length; i++) {
			menuButtons[i].setEnabled(!traveling);
		}
	}

	/**
	 * Enables or disables the Visit button.
	 *
	 * @param enabled true if the current tile has an interactive building
	 */
	public void setVisitEnabled(boolean enabled) {
		visitButton.setEnabled(enabled);
	}

	/**
	 * Appends a line to the scrolling message log.
	 *
	 * @param text message to append
	 */
	@Override
	public void setFeedback(String text) {
		String old = getFeedbackArea().getText();
		getFeedbackArea().setText(old.isEmpty() ? text : old + "\n" + text);
		getFeedbackArea().setCaretPosition(getFeedbackArea().getDocument().getLength());
	}

	/**
	 * Clears all messages from the log area.
	 */
	public void clearLog() {
		getFeedbackArea().setText("");
	}

	/**
	 * Returns the text displayed on the given map tile.
	 *
	 * @param row tile row
	 * @param col tile column
	 * @return tile label text, or null if out of bounds
	 */
	public String getTileText(int row, int col) {
		String text = null;
		if (row >= 0 && row < tiles.length && col >= 0 && col < tiles.length) {
			text = tiles[row][col].getText();
		}
		return text;
	}

	/**
	 * Returns the current side length of the rendered map grid.
	 *
	 * @return map size
	 */
	public int getMapSize() {
		return tiles.length;
	}

	/**
	 * Checks whether the button matching the given action command is enabled.
	 *
	 * @param command action command
	 * @return true if the matching button is enabled
	 */
	public boolean isCommandEnabled(String command) {
		boolean enabled = false;
		ArrayList<JButton> all = getAllButtons();
		for (int i = 0; i < all.size(); i++) {
			if (all.get(i).getActionCommand().equals(command)) {
				enabled = all.get(i).isEnabled();
			}
		}
		return enabled;
	}

	/**
	 * Returns a flat list of all buttons on this panel.
	 *
	 * @return list of buttons
	 */
	private ArrayList<JButton> getAllButtons() {
		ArrayList<JButton> all = new ArrayList<>();
		all.add(travelButton);
		all.add(visitButton);
		for (int i = 0; i < 4; i++) {
			all.add(straightButtons[i]);
			all.add(diagonalButtons[i]);
		}
		for (int i = 0; i < menuButtons.length; i++) {
			all.add(menuButtons[i]);
		}
		return all;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param listener action listener
	 */
	@Override
	public void setActionListener(ActionListener listener) {
		ArrayList<JButton> all = getAllButtons();
		for (int i = 0; i < all.size(); i++) {
			all.get(i).addActionListener(listener);
		}
	}
}
