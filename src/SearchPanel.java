import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Search screen allowing the player to pick a candy type and flavor
 * and view which unlocked factories produce it.
 */
public class SearchPanel extends BasePanel {
	// Candy type selector.
	private JComboBox<String> typeBox;

	// Candy flavor selector.
	private JComboBox<String> flavorBox;

	// Text area displaying matching factories.
	private JTextArea resultArea;

	// Button to execute the search.
	private JButton searchButton;

	// Button to return to the world map.
	private JButton backButton;

	/**
	 * Initializes the candy search screen layout.
	 */
	public SearchPanel() {
		super("Search Candies", 2);

		JPanel form = createPlainPanel();
		form.setLayout(new GridLayout(2, 2, 8, 8));
		form.setBorder(createCardBorder("Which candy are you looking for?"));
		typeBox = new JComboBox<>();
		typeBox.setFont(BODY_FONT);
		typeBox.setActionCommand(GameView.CMD_SEARCH_TYPE);
		flavorBox = new JComboBox<>();
		flavorBox.setFont(BODY_FONT);
		form.add(new JLabel("Candy type:"));
		form.add(typeBox);
		form.add(new JLabel("Flavor:"));
		form.add(flavorBox);

		resultArea = new JTextArea(12, 40);
		resultArea.setEditable(false);
		resultArea.setLineWrap(true);
		resultArea.setWrapStyleWord(true);
		resultArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
		resultArea.setForeground(TEXT);
		resultArea.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
		JScrollPane scroll = createCardScroll(resultArea, "Factories that produce it");

		JPanel center = createPlainPanel();
		center.setLayout(new BorderLayout(8, 8));
		center.add(form, BorderLayout.NORTH);
		center.add(scroll, BorderLayout.CENTER);
		add(center, BorderLayout.CENTER);

		JPanel side = createPlainPanel();
		side.setLayout(new GridLayout(0, 1, 6, 6));
		searchButton = createButton("Search", GameView.CMD_DO_SEARCH, BUTTON_STRONG);
		backButton = createButton("Back to Map", GameView.CMD_BACK, BUTTON);
		side.add(searchButton);
		side.add(backButton);
		addSideControls(side);
	}

	/**
	 * Populates the candy type dropdown.
	 *
	 * @param types candy type names
	 */
	public void setTypes(String[] types) {
		typeBox.removeAllItems();
		for (int i = 0; i < types.length; i++) {
			typeBox.addItem(types[i]);
		}
	}

	/**
	 * Populates the flavor dropdown.
	 *
	 * @param flavors flavor options
	 */
	public void setFlavors(String[] flavors) {
		flavorBox.removeAllItems();
		for (int i = 0; i < flavors.length; i++) {
			flavorBox.addItem(flavors[i]);
		}
	}

	/**
	 * Enables or disables the flavor dropdown.
	 *
	 * @param enabled true if the selected candy type has flavors
	 */
	public void setFlavorEnabled(boolean enabled) {
		flavorBox.setEnabled(enabled);
	}

	/**
	 * Returns whether the flavor dropdown is currently enabled.
	 *
	 * @return true if enabled
	 */
	public boolean isFlavorEnabled() {
		return flavorBox.isEnabled();
	}

	/**
	 * Returns the currently selected candy type.
	 *
	 * @return selected type, or empty string if none
	 */
	public String getSelectedType() {
		Object item = typeBox.getSelectedItem();
		return item == null ? "" : item.toString();
	}

	/**
	 * Selects a candy type in the dropdown.
	 *
	 * @param type candy type to select
	 */
	public void setSelectedType(String type) {
		typeBox.setSelectedItem(type);
	}

	/**
	 * Returns the currently selected flavor option.
	 *
	 * @return selected flavor, or empty string if none
	 */
	public String getSelectedFlavor() {
		Object item = flavorBox.getSelectedItem();
		return item == null ? "" : item.toString();
	}

	/**
	 * Selects a flavor option in the dropdown.
	 *
	 * @param flavor flavor to select
	 */
	public void setSelectedFlavor(String flavor) {
		flavorBox.setSelectedItem(flavor);
	}

	/**
	 * Sets the text shown in the search results box.
	 *
	 * @param text result text
	 */
	public void setResult(String text) {
		resultArea.setText(text);
	}

	/**
	 * Returns the current search results text.
	 *
	 * @return result text
	 */
	public String getResult() {
		return resultArea.getText();
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param listener action listener
	 */
	@Override
	public void setActionListener(ActionListener listener) {
		typeBox.addActionListener(listener);
		searchButton.addActionListener(listener);
		backButton.addActionListener(listener);
	}
}
