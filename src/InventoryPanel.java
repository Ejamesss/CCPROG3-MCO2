import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * Inventory screen showing grouped candy counts and controls to discard
 * a chosen quantity of a selected candy kind.
 */
public class InventoryPanel extends BasePanel {
	// Backing list model for displayed candy rows.
	private DefaultListModel<String> listModel;

	// List component displaying grouped candies.
	private JList<String> itemList;

	// Parallel array of counts per listed candy kind.
	private int[] counts;

	// Inventory usage readout label.
	private JLabel capacityLabel;

	// Spinner for choosing how many candies to discard.
	private JSpinner quantitySpinner;

	// Button to discard the selected candies.
	private JButton discardButton;

	// Button to return to the world map.
	private JButton backButton;

	/**
	 * Initializes the inventory screen layout.
	 */
	public InventoryPanel() {
		super("Inventory", 3);
		counts = new int[0];

		listModel = new DefaultListModel<>();
		itemList = new JList<>(listModel);
		itemList.setFont(new Font("SansSerif", Font.PLAIN, 16));
		itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		itemList.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				updateQuantityLimit();
			}
		});
		itemList.setForeground(TEXT);
		itemList.setFixedCellHeight(30);
		itemList.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		JScrollPane scroll = createCardScroll(itemList, "Candies (select one kind to discard)");
		JPanel center = createPlainPanel();
		center.setLayout(new BorderLayout());
		center.add(scroll, BorderLayout.CENTER);
		add(center, BorderLayout.CENTER);

		JPanel side = createPlainPanel();
		side.setLayout(new GridLayout(0, 1, 6, 6));
		side.setBorder(createCardBorder("Discard"));
		capacityLabel = new JLabel(" ");
		capacityLabel.setFont(BUTTON_FONT);
		capacityLabel.setForeground(TITLE_COLOR);
		side.add(capacityLabel);
		JLabel quantityLabel = new JLabel("Quantity to discard:");
		quantityLabel.setForeground(TEXT);
		side.add(quantityLabel);
		quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
		quantitySpinner.setFont(BODY_FONT);
		side.add(quantitySpinner);
		discardButton = createButton("Discard", GameView.CMD_DISCARD, BUTTON_EXIT);
		backButton = createButton("Back to Map", GameView.CMD_BACK, BUTTON);
		side.add(discardButton);
		side.add(new JLabel(""));
		side.add(backButton);
		addSideControls(side);
	}

	/**
	 * Populates the candy list and updates discard controls.
	 *
	 * @param lines      formatted row strings (e.g. "Ube Lollipop x5")
	 * @param kindCounts quantity available for each corresponding row
	 */
	public void setItems(String[] lines, int[] kindCounts) {
		listModel.clear();
		counts = kindCounts.clone();
		for (int i = 0; i < lines.length; i++) {
			listModel.addElement(lines[i]);
		}
		if (lines.length > 0) {
			itemList.setSelectedIndex(0);
		} else {
			listModel.addElement("(Your inventory is empty.)");
		}
		discardButton.setEnabled(lines.length > 0);
		updateQuantityLimit();
	}

	/**
	 * Adjusts the spinner upper bound to match the currently selected candy's count.
	 */
	private void updateQuantityLimit() {
		int index = getSelectedIndex();
		int max = (index >= 0) ? counts[index] : 1;
		int value = Math.min((Integer) quantitySpinner.getValue(), Math.max(max, 1));
		quantitySpinner.setModel(new SpinnerNumberModel(Math.max(value, 1), 1, Math.max(max, 1), 1));
	}

	/**
	 * Updates the inventory slot usage label.
	 *
	 * @param used     used slots
	 * @param capacity total slot capacity
	 */
	public void setCapacity(int used, int capacity) {
		capacityLabel.setText("Slots used: " + used + "/" + capacity);
	}

	/**
	 * Returns the index of the selected candy kind, or -1 if none is selected.
	 *
	 * @return selected index, or -1
	 */
	public int getSelectedIndex() {
		int index = itemList.getSelectedIndex();
		if (index >= counts.length) {
			index = -1;
		}
		return index;
	}

	/**
	 * Selects the candy kind at the given list index.
	 *
	 * @param index row index
	 */
	public void setSelectedIndex(int index) {
		itemList.setSelectedIndex(index);
	}

	/**
	 * Returns the current value of the quantity spinner.
	 *
	 * @return discard quantity
	 */
	public int getQuantity() {
		return (Integer) quantitySpinner.getValue();
	}

	/**
	 * Sets the spinner value, clamped between 1 and the selected candy's maximum.
	 *
	 * @param quantity desired discard quantity
	 */
	public void setQuantity(int quantity) {
		SpinnerNumberModel model = (SpinnerNumberModel) quantitySpinner.getModel();
		int max = (Integer) model.getMaximum();
		quantitySpinner.setValue(Math.max(1, Math.min(quantity, max)));
	}

	/**
	 * Returns how many distinct candy kinds are listed.
	 *
	 * @return number of candy rows
	 */
	public int getItemCount() {
		return counts.length;
	}

	/**
	 * Returns the display text for the given candy row.
	 *
	 * @param index row index
	 * @return row text, or null if out of bounds
	 */
	public String getItemText(int index) {
		String text = null;
		if (index >= 0 && index < counts.length) {
			text = listModel.get(index);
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
		discardButton.addActionListener(listener);
		backButton.addActionListener(listener);
	}
}
