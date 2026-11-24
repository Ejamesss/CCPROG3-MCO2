import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;

/**
 * Main game window managing screen transitions via CardLayout, modal dialogs,
 * and shared button action command constants.
 */
public class GameView extends JFrame {
	// Card name for the start screen.
	public static final String START = "start";

	// Card name for the world map screen.
	public static final String WORLD = "world";

	// Card name for the factory screen.
	public static final String FACTORY = "factory";

	// Card name for the inventory screen.
	public static final String INVENTORY = "inventory";

	// Card name for the candy search screen.
	public static final String SEARCH = "search";

	// Card name for the orders screen.
	public static final String ORDERS = "orders";

	// Card name for the player info screen.
	public static final String PLAYER_INFO = "playerInfo";

	// Card name for the leaderboard screen.
	public static final String LEADERBOARD = "leaderboard";

	// Action command to start a new game.
	public static final String CMD_START = "Start";

	// Action command to open the instructions dialog.
	public static final String CMD_HOW_TO_PLAY = "HowToPlay";

	// Action command to open settings.
	public static final String CMD_SETTINGS = "Settings";

	// Action command to open the leaderboard.
	public static final String CMD_LEADERBOARD = "Leaderboard";

	// Action command to exit the application.
	public static final String CMD_EXIT = "Exit";

	// Action command to toggle travel mode.
	public static final String CMD_TRAVEL = "Travel";

	// Action command to move up.
	public static final String CMD_MOVE_UP = "MoveUp";

	// Action command to move down.
	public static final String CMD_MOVE_DOWN = "MoveDown";

	// Action command to move left.
	public static final String CMD_MOVE_LEFT = "MoveLeft";

	// Action command to move right.
	public static final String CMD_MOVE_RIGHT = "MoveRight";

	// Action command to move up-left.
	public static final String CMD_MOVE_UP_LEFT = "MoveUpLeft";

	// Action command to move up-right.
	public static final String CMD_MOVE_UP_RIGHT = "MoveUpRight";

	// Action command to move down-left.
	public static final String CMD_MOVE_DOWN_LEFT = "MoveDownLeft";

	// Action command to move down-right.
	public static final String CMD_MOVE_DOWN_RIGHT = "MoveDownRight";

	// Action command to visit the building on the current tile.
	public static final String CMD_VISIT = "Visit";

	// Action command to open Search Candies.
	public static final String CMD_SEARCH = "Search";

	// Action command fired when the search candy type changes.
	public static final String CMD_SEARCH_TYPE = "SearchType";

	// Action command to execute a candy search.
	public static final String CMD_DO_SEARCH = "DoSearch";

	// Action command to open View Orders.
	public static final String CMD_ORDERS = "Orders";

	// Action command to open Inventory.
	public static final String CMD_INVENTORY = "Inventory";

	// Action command to discard selected candies.
	public static final String CMD_DISCARD = "Discard";

	// Action command to open Player Info.
	public static final String CMD_PLAYER_INFO = "PlayerInfo";

	// Action command to quit the current shift.
	public static final String CMD_QUIT = "Quit";

	// Action command to pick up selected factory tiles.
	public static final String CMD_PICK_UP = "PickUp";

	// Action command to select all factory tiles.
	public static final String CMD_SELECT_ALL = "SelectAll";

	// Action command to clear factory tile selection.
	public static final String CMD_CLEAR_SELECTION = "ClearSelection";

	// Action command to exit the factory screen.
	public static final String CMD_EXIT_FACTORY = "ExitFactory";

	// Action command to return to the previous screen.
	public static final String CMD_BACK = "Back";

	// Layout switching between game screens.
	private CardLayout cards;

	// Container holding all screen panels.
	private JPanel cardPanel;

	// Name of the currently displayed card.
	private String currentCard;

	// List of all registered screen panels.
	private ArrayList<BasePanel> screens;

	// Main menu screen.
	private StartPanel startPanel;

	// World map screen.
	private WorldPanel worldPanel;

	// Factory candy grid screen.
	private FactoryPanel factoryPanel;

	// Inventory management screen.
	private InventoryPanel inventoryPanel;

	// Candy search screen.
	private SearchPanel searchPanel;

	// Orders overview screen.
	private ReportPanel ordersPanel;

	// Player statistics screen.
	private ReportPanel playerInfoPanel;

	// Leaderboard screen.
	private LeaderboardPanel leaderboardPanel;

	/**
	 * Constructs the game window and initializes all screens.
	 */
	public GameView() {
		super("Candy Courier");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		applyTheme();

		startPanel = new StartPanel();
		worldPanel = new WorldPanel();
		factoryPanel = new FactoryPanel();
		inventoryPanel = new InventoryPanel();
		searchPanel = new SearchPanel();
		ordersPanel = new ReportPanel("View Orders");
		playerInfoPanel = new ReportPanel("Player Info");
		leaderboardPanel = new LeaderboardPanel();

		cards = new CardLayout();
		cardPanel = new JPanel(cards);
		screens = new ArrayList<>();
		addScreen(startPanel, START);
		addScreen(worldPanel, WORLD);
		addScreen(factoryPanel, FACTORY);
		addScreen(inventoryPanel, INVENTORY);
		addScreen(searchPanel, SEARCH);
		addScreen(ordersPanel, ORDERS);
		addScreen(playerInfoPanel, PLAYER_INFO);
		addScreen(leaderboardPanel, LEADERBOARD);

		getContentPane().add(cardPanel);
		setMinimumSize(new Dimension(1000, 760));
		setPreferredSize(new Dimension(1100, 840));
		pack();
		setLocationRelativeTo(null);
		showCard(START);
	}

	/**
	 * Configures default Swing UIManager colors and fonts to match the game theme.
	 */
	private static void applyTheme() {
		Color panel = new Color(250, 247, 250);
		UIManager.put("OptionPane.background", panel);
		UIManager.put("Panel.background", panel);
		UIManager.put("OptionPane.messageForeground", BasePanel.TEXT);
		UIManager.put("OptionPane.messageFont", BasePanel.BODY_FONT);
		UIManager.put("OptionPane.buttonFont", BasePanel.BUTTON_FONT);
		UIManager.put("Button.background", BasePanel.BUTTON);
		UIManager.put("ToggleButton.select", BasePanel.BUTTON_ALT);
		UIManager.put("List.selectionBackground", BasePanel.BUTTON_ALT);
		UIManager.put("List.selectionForeground", BasePanel.TEXT);
		UIManager.put("Table.selectionBackground", BasePanel.BUTTON_ALT);
		UIManager.put("TableHeader.background", BasePanel.BUTTON);
		UIManager.put("ToolTip.background", Color.WHITE);
	}

	/**
	 * Registers a screen panel with the card layout.
	 *
	 * @param screen panel to add
	 * @param name   card key
	 */
	private void addScreen(BasePanel screen, String name) {
		screens.add(screen);
		cardPanel.add(screen, name);
	}

	/**
	 * Attaches an ActionListener to every registered screen panel.
	 *
	 * @param listener action listener
	 */
	public void setActionListener(ActionListener listener) {
		for (int i = 0; i < screens.size(); i++) {
			screens.get(i).setActionListener(listener);
		}
	}

	/**
	 * Displays the screen identified by the given card key.
	 *
	 * @param name card key
	 */
	public void showCard(String name) {
		cards.show(cardPanel, name);
		currentCard = name;
	}

	/**
	 * Returns the key of the currently visible card.
	 *
	 * @return current card name
	 */
	public String getCurrentCard() {
		return currentCard;
	}

	/**
	 * Shows a Yes/No confirmation dialog.
	 *
	 * @param question prompt text
	 * @return true if the user selected Yes
	 */
	public boolean confirm(String question) {
		int answer = JOptionPane.showConfirmDialog(this, question, "Candy Courier",
				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
		return answer == JOptionPane.YES_OPTION;
	}

	/**
	 * Prompts the user to enter a line of text.
	 *
	 * @param question prompt text
	 * @return entered text, or null if cancelled
	 */
	public String askText(String question) {
		return JOptionPane.showInputDialog(this, question, "Candy Courier", JOptionPane.PLAIN_MESSAGE);
	}

	/**
	 * Displays an option dialog with custom choice buttons.
	 *
	 * @param title    dialog title
	 * @param question prompt message
	 * @param choices  button labels
	 * @return selected option index, or -1 if closed
	 */
	public int choose(String title, String question, String[] choices) {
		return JOptionPane.showOptionDialog(this, question, title, JOptionPane.DEFAULT_OPTION,
				JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
	}

	/**
	 * Displays a scrollable information message dialog.
	 *
	 * @param title dialog title
	 * @param text  message body
	 */
	public void showMessage(String title, String text) {
		JTextArea area = new JTextArea(text);
		area.setEditable(false);
		area.setFont(BasePanel.BODY_FONT);
		area.setBackground(BasePanel.BACKGROUND);
		JScrollPane scroll = new JScrollPane(area);
		int lines = text.split("\n").length;
		scroll.setPreferredSize(new Dimension(480, Math.min(420, 40 + lines * 20)));
		JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Closes and disposes the window.
	 */
	public void close() {
		dispose();
	}

	/**
	 * Returns the start screen panel.
	 *
	 * @return start panel
	 */
	public StartPanel getStartPanel() {
		return startPanel;
	}

	/**
	 * Returns the world map panel.
	 *
	 * @return world panel
	 */
	public WorldPanel getWorldPanel() {
		return worldPanel;
	}

	/**
	 * Returns the factory panel.
	 *
	 * @return factory panel
	 */
	public FactoryPanel getFactoryPanel() {
		return factoryPanel;
	}

	/**
	 * Returns the inventory panel.
	 *
	 * @return inventory panel
	 */
	public InventoryPanel getInventoryPanel() {
		return inventoryPanel;
	}

	/**
	 * Returns the search panel.
	 *
	 * @return search panel
	 */
	public SearchPanel getSearchPanel() {
		return searchPanel;
	}

	/**
	 * Returns the orders report panel.
	 *
	 * @return orders panel
	 */
	public ReportPanel getOrdersPanel() {
		return ordersPanel;
	}

	/**
	 * Returns the player info report panel.
	 *
	 * @return player info panel
	 */
	public ReportPanel getPlayerInfoPanel() {
		return playerInfoPanel;
	}

	/**
	 * Returns the leaderboard panel.
	 *
	 * @return leaderboard panel
	 */
	public LeaderboardPanel getLeaderboardPanel() {
		return leaderboardPanel;
	}
}
