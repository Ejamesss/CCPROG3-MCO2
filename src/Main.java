import javax.swing.UIManager;

/**
 * Entry point for Candy Courier. Sets up the look and feel, initializes the
 * leaderboard, view, and controller, and displays the game window.
 */
public class Main {
	// Prevents instantiation.
	private Main() {
	}

	/**
	 * Launches the application.
	 *
	 * @param args command-line arguments (unused)
	 */
	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception e) {
			System.err.println("Using the default look and feel.");
		}
		Leaderboard leaderboard = new Leaderboard(Leaderboard.DEFAULT_FILE);
		GameView view = new GameView();
		GameController controller = new GameController(view, leaderboard);
		view.setVisible(true);
	}
}
