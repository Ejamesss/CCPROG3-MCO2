import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/**
 * Factory screen displaying the selectable candy grid, factory details,
 * and controls for picking up selected tiles or exiting back to the map.
 */
public class FactoryPanel extends BasePanel {
	// Grid container holding tile toggle buttons.
	private JPanel gridPanel;

	// Toggle buttons for each tile indexed by [row][col].
	private JToggleButton[][] tileButtons;

	// Label showing the current factory name.
	private JLabel factoryLabel;

	// Label showing current inventory slots used.
	private JLabel inventoryLabel;

	// Label showing count of selected tiles.
	private JLabel selectedLabel;

	// Text area listing candies produced by this factory.
	private JTextArea productsArea;

	// Button to pick up selected tiles.
	private JButton pickUpButton;

	// Button to select all non-empty tiles.
	private JButton selectAllButton;

	// Button to clear the current tile selection.
	private JButton clearButton;

	// Button to leave the factory.
	private JButton exitButton;

	/**
	 * Initializes the factory screen layout.
	 */
	public FactoryPanel() {
		super("Factory", 5);
		tileButtons = new JToggleButton[0][0];

		gridPanel = createPlainPanel();
		gridPanel.setPreferredSize(new Dimension(600, 560));
		JPanel gridArea = createPlainPanel();
		gridArea.setLayout(new BorderLayout());
		gridArea.setBorder(createCardBorder("Candy Grid (click tiles to select them)"));
		gridArea.add(gridPanel, BorderLayout.CENTER);
		JLabel legend = new JLabel("<html>CORN = Candy Corn, CANE = Candy Cane, GU = Gummy, LO = Lollipop, "
				+ "MA = Marshmallow, PA = Pastillas, YE = Yema, PO = Polvoron<br>U = Ube, M = Mango, "
				+ "Mc = Macapuno, P = Pandan, T = Tablea, J = Jackfruit, D = Durian, -- = empty slot</html>",
				SwingConstants.CENTER);
		legend.setFont(new Font("SansSerif", Font.PLAIN, 12));
		legend.setForeground(TEXT);
		gridArea.add(legend, BorderLayout.SOUTH);
		add(gridArea, BorderLayout.CENTER);

		JPanel side = createPlainPanel();
		side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

		JPanel info = createPlainPanel();
		info.setLayout(new GridLayout(3, 1, 2, 2));
		info.setBorder(createCardBorder("Factory"));
		factoryLabel = new JLabel(" ");
		inventoryLabel = new JLabel(" ");
		selectedLabel = new JLabel("Selected tiles: 0");
		factoryLabel.setFont(BUTTON_FONT);
		inventoryLabel.setFont(BODY_FONT);
		selectedLabel.setFont(BODY_FONT);
		info.add(factoryLabel);
		info.add(inventoryLabel);
		info.add(selectedLabel);
		side.add(info);

		productsArea = new JTextArea(6, 18);
		productsArea.setEditable(false);
		productsArea.setLineWrap(true);
		productsArea.setWrapStyleWord(true);
		productsArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
		productsArea.setForeground(TEXT);
		productsArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
		side.add(createCardScroll(productsArea, "Produces"));

		JPanel buttons = createPlainPanel();
		buttons.setLayout(new GridLayout(4, 1, 4, 4));
		buttons.setBorder(createCardBorder("Actions"));
		pickUpButton = createButton("Pick Up Selected", GameView.CMD_PICK_UP, BUTTON_STRONG);
		selectAllButton = createButton("Select All", GameView.CMD_SELECT_ALL, BUTTON);
		clearButton = createButton("Clear Selection", GameView.CMD_CLEAR_SELECTION, BUTTON_ALT);
		exitButton = createButton("Exit Factory", GameView.CMD_EXIT_FACTORY, BUTTON_EXIT);
		buttons.add(pickUpButton);
		buttons.add(selectAllButton);
		buttons.add(clearButton);
		buttons.add(exitButton);
		side.add(buttons);
		add(side, BorderLayout.EAST);
	}

	/**
	 * Rebuilds the candy grid from the given tile codes and full candy names.
	 *
	 * @param codes short candy codes by [row][col], or null for empty tiles
	 * @param names full candy names for tooltips, or null for empty tiles
	 */
	public void setGrid(String[][] codes, String[][] names) {
		int size = codes.length;
		gridPanel.removeAll();
		gridPanel.setLayout(new GridLayout(size + 1, size + 1, 2, 2));
		tileButtons = new JToggleButton[size][size];
		Font font = BUTTON_FONT.deriveFont(size > 8 ? 10f : 12f);
		gridPanel.add(new JLabel(""));
		for (int col = 0; col < size; col++) {
			gridPanel.add(createIndexLabel(col + 1));
		}
		for (int row = 0; row < size; row++) {
			gridPanel.add(createIndexLabel(row + 1));
			for (int col = 0; col < size; col++) {
				JToggleButton tile = new JToggleButton(codes[row][col] == null ? "--" : codes[row][col]) {
					@Override
					protected void paintComponent(Graphics g) {
						Graphics2D g2 = (Graphics2D) g.create();
						CandyButton.paintCandy(g2, this, getBackground(), isSelected());
						g2.dispose();
						super.paintComponent(g);
					}
				};
				tile.setFont(font);
				tile.setFocusPainted(false);
				tile.setContentAreaFilled(false);
				tile.setBorderPainted(false);
				tile.setOpaque(false);
				tile.setForeground(TEXT);
				tile.setMargin(new java.awt.Insets(1, 1, 1, 1));
				tile.setBackground(candyColor(codes[row][col]));
				tile.setEnabled(codes[row][col] != null);
				tile.setToolTipText(names[row][col] == null ? "Empty slot"
						: names[row][col] + " (row " + (row + 1) + ", column " + (col + 1) + ")");
				tile.addItemListener(new ItemListener() {
					@Override
					public void itemStateChanged(ItemEvent e) {
						updateSelectedCount();
					}
				});
				tileButtons[row][col] = tile;
				gridPanel.add(tile);
			}
		}
		updateSelectedCount();
		gridPanel.revalidate();
		gridPanel.repaint();
	}

	/**
	 * Creates a 1-based row/column index label along the grid border.
	 *
	 * @param number display number
	 * @return index label
	 */
	private JLabel createIndexLabel(int number) {
		JLabel label = new JLabel(String.valueOf(number), SwingConstants.CENTER);
		label.setFont(new Font("SansSerif", Font.PLAIN, 11));
		label.setForeground(Color.GRAY);
		return label;
	}

	/**
	 * Maps a short candy code to its tile fill color.
	 *
	 * @param code candy code, or null for empty
	 * @return tile background color
	 */
	private Color candyColor(String code) {
		Color color = new Color(236, 236, 240);
		if (code != null) {
			if (code.equals("CORN")) {
				color = new Color(250, 220, 150);
			} else if (code.equals("CANE")) {
				color = new Color(246, 184, 190);
			} else if (code.startsWith("GU")) {
				color = new Color(196, 230, 214);
			} else if (code.startsWith("LO")) {
				color = new Color(244, 199, 188);
			} else if (code.startsWith("MA")) {
				color = new Color(222, 226, 246);
			} else if (code.startsWith("PA")) {
				color = new Color(245, 228, 205);
			} else if (code.startsWith("YE")) {
				color = new Color(250, 236, 170);
			} else {
				color = new Color(212, 192, 227);
			}
		}
		return color;
	}

	/**
	 * Refreshes the selected tile counter label.
	 */
	private void updateSelectedCount() {
		selectedLabel.setText("Selected tiles: " + getSelectedTiles().size());
	}

	/**
	 * Returns all currently selected tile coordinates in row-major order.
	 *
	 * @return list of {row, col} pairs (0-based)
	 */
	public ArrayList<int[]> getSelectedTiles() {
		ArrayList<int[]> selected = new ArrayList<>();
		for (int row = 0; row < tileButtons.length; row++) {
			for (int col = 0; col < tileButtons.length; col++) {
				if (tileButtons[row][col].isSelected() && tileButtons[row][col].isEnabled()) {
					selected.add(new int[] {row, col});
				}
			}
		}
		return selected;
	}

	/**
	 * Sets the selection state of a tile if it is enabled.
	 *
	 * @param row      row index (0-based)
	 * @param col      column index (0-based)
	 * @param selected true to select, false to deselect
	 */
	public void setTileSelected(int row, int col, boolean selected) {
		if (row >= 0 && row < tileButtons.length && col >= 0 && col < tileButtons.length
				&& tileButtons[row][col].isEnabled()) {
			tileButtons[row][col].setSelected(selected);
		}
	}

	/**
	 * Selects every non-empty tile in the grid.
	 */
	public void selectAll() {
		for (int row = 0; row < tileButtons.length; row++) {
			for (int col = 0; col < tileButtons.length; col++) {
				setTileSelected(row, col, true);
			}
		}
	}

	/**
	 * Deselects all tiles in the grid.
	 */
	public void clearSelection() {
		for (int row = 0; row < tileButtons.length; row++) {
			for (int col = 0; col < tileButtons.length; col++) {
				tileButtons[row][col].setSelected(false);
			}
		}
	}

	/**
	 * Updates the factory title, product list, and inventory counter.
	 *
	 * @param name     factory name
	 * @param products formatted list of produced candies
	 * @param used     candies currently carried
	 * @param capacity inventory capacity
	 */
	public void setFactoryInfo(String name, String products, int used, int capacity) {
		setTitleText("Inside " + name);
		factoryLabel.setText(name);
		inventoryLabel.setText("Inventory: " + used + "/" + capacity);
		productsArea.setText(products);
	}

	/**
	 * Returns the label displayed on a grid tile.
	 *
	 * @param row row index (0-based)
	 * @param col column index (0-based)
	 * @return tile label, or null if out of bounds
	 */
	public String getTileText(int row, int col) {
		String text = null;
		if (row >= 0 && row < tileButtons.length && col >= 0 && col < tileButtons.length) {
			text = tileButtons[row][col].getText();
		}
		return text;
	}

	/**
	 * Returns the side length of the currently displayed candy grid.
	 *
	 * @return grid size
	 */
	public int getGridSize() {
		return tileButtons.length;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param listener action listener
	 */
	@Override
	public void setActionListener(ActionListener listener) {
		pickUpButton.addActionListener(listener);
		selectAllButton.addActionListener(listener);
		clearButton.addActionListener(listener);
		exitButton.addActionListener(listener);
	}
}
