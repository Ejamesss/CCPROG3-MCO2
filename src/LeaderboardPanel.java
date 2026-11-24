import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Leaderboard screen showing recorded courier runs sorted from best to worst.
 */
public class LeaderboardPanel extends BasePanel {
	// Table column headers.
	private static final String[] COLUMNS = {"Place", "Name", "Star Rank", "Days Spent", "Total Steps"};

	// Backing model for the leaderboard table.
	private DefaultTableModel tableModel;

	// Table displaying leaderboard records.
	private JTable table;

	// Footer label displaying the leaderboard file location.
	private JLabel fileLabel;

	// Button to return to the previous screen.
	private JButton backButton;

	/**
	 * Initializes the leaderboard table and controls.
	 */
	public LeaderboardPanel() {
		super("Leaderboard", 2);
		tableModel = new DefaultTableModel(COLUMNS, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table = new JTable(tableModel);
		table.setFont(new Font("SansSerif", Font.PLAIN, 15));
		table.setRowHeight(24);
		table.getTableHeader().setFont(BUTTON_FONT);
		table.setForeground(TEXT);
		table.setRowHeight(28);
		table.setShowVerticalLines(false);
		table.setGridColor(new java.awt.Color(235, 230, 240));
		table.getTableHeader().setForeground(TITLE_COLOR);
		JScrollPane scroll = createCardScroll(table, "Best Couriers");
		fileLabel = new JLabel(" ");
		fileLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
		fileLabel.setForeground(TEXT);

		JPanel center = createPlainPanel();
		center.setLayout(new BorderLayout(5, 5));
		center.add(scroll, BorderLayout.CENTER);
		center.add(fileLabel, BorderLayout.SOUTH);
		add(center, BorderLayout.CENTER);

		JPanel side = createPlainPanel();
		side.setLayout(new GridLayout(0, 1, 6, 6));
		backButton = createButton("Back", GameView.CMD_BACK, BUTTON);
		side.add(backButton);
		addSideControls(side);
	}

	/**
	 * Replaces the table contents with the given sorted leaderboard rows.
	 *
	 * @param rows 2D array of table values matching COLUMNS
	 */
	public void setRows(Object[][] rows) {
		tableModel.setRowCount(0);
		for (int i = 0; i < rows.length; i++) {
			tableModel.addRow(rows[i]);
		}
	}

	/**
	 * Returns the number of rows in the leaderboard table.
	 *
	 * @return row count
	 */
	public int getRowCount() {
		return tableModel.getRowCount();
	}

	/**
	 * Returns the string value of a specific table cell.
	 *
	 * @param row    row index
	 * @param column column index
	 * @return cell value as a string
	 */
	public String getValueAt(int row, int column) {
		return String.valueOf(tableModel.getValueAt(row, column));
	}

	/**
	 * Updates the footer label with the leaderboard save path.
	 *
	 * @param path leaderboard file path
	 */
	public void setFilePath(String path) {
		fileLabel.setText("Saved in: " + path + "   (ranked by star rank, then fewest days, then fewest steps)");
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param listener action listener
	 */
	@Override
	public void setActionListener(ActionListener listener) {
		backButton.addActionListener(listener);
	}
}
