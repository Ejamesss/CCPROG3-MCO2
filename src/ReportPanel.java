import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Reusable text report screen with a Back button, used for View Orders
 * and Player Info.
 */
public class ReportPanel extends BasePanel {
	// Read-only text area displaying the report content.
	private JTextArea reportArea;

	// Button to return to the world map.
	private JButton backButton;

	/**
	 * Creates a report screen with the given heading.
	 *
	 * @param title screen title
	 */
	public ReportPanel(String title) {
		super(title, 2);
		reportArea = new JTextArea(20, 50);
		reportArea.setEditable(false);
		reportArea.setFont(new Font("Monospaced", Font.PLAIN, 15));
		reportArea.setForeground(TEXT);
		reportArea.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
		JScrollPane scroll = createCardScroll(reportArea, title);
		JPanel center = createPlainPanel();
		center.setLayout(new BorderLayout());
		center.add(scroll, BorderLayout.CENTER);
		add(center, BorderLayout.CENTER);

		JPanel side = createPlainPanel();
		side.setLayout(new GridLayout(0, 1, 6, 6));
		backButton = createButton("Back to Map", GameView.CMD_BACK, BUTTON);
		side.add(backButton);
		addSideControls(side);
	}

	/**
	 * Updates the report text and scrolls to the top.
	 *
	 * @param text report content
	 */
	public void setReport(String text) {
		reportArea.setText(text);
		reportArea.setCaretPosition(0);
	}

	/**
	 * Returns the currently displayed report text.
	 *
	 * @return report content
	 */
	public String getReport() {
		return reportArea.getText();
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
