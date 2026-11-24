import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * Handles user input from the GUI panels, invokes the corresponding GameModel
 * actions, and refreshes the view to reflect the updated game state.
 */
public class GameController implements ActionListener {
	// Dropdown label representing any flavor in Search Candies.
	public static final String ANY_FLAVOR_CHOICE = "Any flavor";

	// Main application window.
	private GameView view;

	// Shared leaderboard across games.
	private Leaderboard leaderboard;

	// Active game session, or null when on the start/leaderboard menu.
	private GameModel model;

	// Tracks whether travel controls are currently active.
	private boolean traveling;

	/**
	 * Connects the view and leaderboard, initializes search dropdown options,
	 * and displays the start screen.
	 *
	 * @param view        the game window
	 * @param leaderboard the shared leaderboard
	 */
	public GameController(GameView view, Leaderboard leaderboard) {
		this.view = view;
		this.leaderboard = leaderboard;
		this.model = null;
		this.traveling = false;
		view.setActionListener(this);

		String[] flavors = Candy.getAllFlavors();
		String[] flavorChoices = new String[flavors.length + 1];
		flavorChoices[0] = ANY_FLAVOR_CHOICE;
		for (int i = 0; i < flavors.length; i++) {
			flavorChoices[i + 1] = flavors[i];
		}
		view.getSearchPanel().setTypes(Candy.getAllTypes());
		view.getSearchPanel().setFlavors(flavorChoices);
		updateFlavorChoice();
		view.showCard(GameView.START);
	}

	/**
	 * Dispatches button and control actions based on their action command.
	 *
	 * @param e action event fired by a view component
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		String command = e.getActionCommand();
		switch (command) {
			case GameView.CMD_START:
				startGame();
				break;
			case GameView.CMD_HOW_TO_PLAY:
				showHowToPlay();
				break;
			case GameView.CMD_SETTINGS:
				showSettings();
				break;
			case GameView.CMD_LEADERBOARD:
				showLeaderboard();
				break;
			case GameView.CMD_EXIT:
				view.close();
				break;
			case GameView.CMD_TRAVEL:
				toggleTravel();
				break;
			case GameView.CMD_MOVE_UP:
				move(0, -1);
				break;
			case GameView.CMD_MOVE_DOWN:
				move(0, 1);
				break;
			case GameView.CMD_MOVE_LEFT:
				move(-1, 0);
				break;
			case GameView.CMD_MOVE_RIGHT:
				move(1, 0);
				break;
			case GameView.CMD_MOVE_UP_LEFT:
				move(-1, -1);
				break;
			case GameView.CMD_MOVE_UP_RIGHT:
				move(1, -1);
				break;
			case GameView.CMD_MOVE_DOWN_LEFT:
				move(-1, 1);
				break;
			case GameView.CMD_MOVE_DOWN_RIGHT:
				move(1, 1);
				break;
			case GameView.CMD_VISIT:
				visitBuilding();
				break;
			case GameView.CMD_PICK_UP:
				pickUp();
				break;
			case GameView.CMD_SELECT_ALL:
				view.getFactoryPanel().selectAll();
				break;
			case GameView.CMD_CLEAR_SELECTION:
				view.getFactoryPanel().clearSelection();
				break;
			case GameView.CMD_EXIT_FACTORY:
				exitFactory();
				break;
			case GameView.CMD_SEARCH:
				showSearch();
				break;
			case GameView.CMD_SEARCH_TYPE:
				updateFlavorChoice();
				break;
			case GameView.CMD_DO_SEARCH:
				search();
				break;
			case GameView.CMD_ORDERS:
				showOrders();
				break;
			case GameView.CMD_INVENTORY:
				showInventory();
				break;
			case GameView.CMD_DISCARD:
				discard();
				break;
			case GameView.CMD_PLAYER_INFO:
				showPlayerInfo();
				break;
			case GameView.CMD_QUIT:
				quitGame();
				break;
			case GameView.CMD_BACK:
				goBack();
				break;
			default:
				break;
		}
	}

	/**
	 * Prompts for a courier name and starts a new game session if valid.
	 */
	public void startGame() {
		String typed = view.askText("Enter your courier name:");
		String name = (typed == null) ? null : typed.trim();
		if (name == null) {
			view.getStartPanel().setFeedback("Start cancelled.");
		} else if (name.isEmpty()) {
			view.getStartPanel().setFeedback("Error: the name cannot be empty. Please type a courier name.");
			view.showMessage("Start Shift", "Error: the name cannot be empty. Please type a courier name.");
		} else {
			model = new GameModel(name, leaderboard);
			traveling = false;
			view.getStartPanel().setFeedback("Shift started for " + name + ".");
			view.getWorldPanel().clearLog();
			view.getWorldPanel().setFeedback("Welcome, " + name + "! It is Day 1. You start at your home "
					+ GameModel.formatPosition(model.getPlayer().getX(), model.getPlayer().getY())
					+ ". Press Travel to start moving.");
			refreshWorld();
			view.showCard(GameView.WORLD);
		}
	}

	/**
	 * Displays the game instructions dialog.
	 */
	public void showHowToPlay() {
		view.showMessage("How to Play",
				"Deliver candies from factories to houses and become a 5-star courier!\n\n"
				+ "1. Press Travel, then move with the direction buttons or the arrow keys.\n"
				+ "2. Land on a factory (F#) and enter it. Select candy tiles and press Pick Up Selected.\n"
				+ "3. Use View Orders to see what each house (#A, #B, ...) wants and how much XP it gives.\n"
				+ "4. Land on a house with every candy it ordered and deliver to earn XP.\n"
				+ "5. Factories do not restock by themselves: go HOME and call it a day to refresh them.\n"
				+ "6. Ranking up grows the world, unlocks new factories and houses, and gives more inventory.\n"
				+ "   Diagonal moves unlock at 3-star.\n"
				+ "7. Use Search Candies to find which factory makes a candy.\n"
				+ "8. Exit travel mode to use the menu. Quitting saves your stats to the leaderboard.\n\n"
				+ "The game ends when you are a 5-star courier and every order is delivered.\n"
				+ "The leaderboard ranks by star rank, then fewest days, then fewest steps.");
	}

	/**
	 * Opens the settings dialog allowing the user to view the leaderboard or its save path.
	 */
	public void showSettings() {
		String[] choices = {"View Leaderboard", "Leaderboard File", "Back"};
		int choice = view.choose("Settings", "What would you like to do?", choices);
		if (choice == 0) {
			showLeaderboard();
		} else if (choice == 1) {
			view.showMessage("Leaderboard File", "The leaderboard is saved in:\n"
					+ new java.io.File(leaderboard.getFilePath()).getAbsolutePath()
					+ "\n\nEach line is: name|star rank|days spent|total steps\n"
					+ "Records: " + leaderboard.size());
		}
	}

	/**
	 * Toggles between travel mode and menu mode on the world screen.
	 */
	public void toggleTravel() {
		if (model != null) {
			traveling = !traveling;
			if (traveling) {
				view.getWorldPanel().setFeedback("Travel mode: use the direction buttons or the arrow keys. "
						+ "Press Exit Travel Mode to use the menu.");
			} else {
				view.getWorldPanel().setFeedback("You exited travel mode.");
			}
			refreshWorld();
		}
	}

	/**
	 * Moves the player by one tile while in travel mode and triggers any building event on arrival.
	 *
	 * @param dx column step (-1, 0, or 1)
	 * @param dy row step (-1, 0, or 1)
	 */
	public void move(int dx, int dy) {
		if (model != null && traveling) {
			boolean allowed = model.canMove(dx, dy);
			view.getWorldPanel().setFeedback(model.move(dx, dy));
			refreshWorld();
			if (allowed) {
				handleArrival();
			}
		}
	}

	/**
	 * Re-triggers the event of the building on the player's current tile.
	 */
	public void visitBuilding() {
		if (model != null && traveling) {
			handleArrival();
		}
	}

	/**
	 * Handles landing on a building by showing its arrival message and prompting for its action.
	 */
	private void handleArrival() {
		Building building = model.getBuildingHere();
		if (building != null && building.hasEvent()) {
			Player player = model.getPlayer();
			view.getWorldPanel().setFeedback(building.getArrivalMessage(player));
			String prompt = building.getPrompt(player);
			if (prompt != null) {
				if (view.confirm(prompt)) {
					int rankBefore = player.getStarRank();
					String result = building.accept(model);
					view.getWorldPanel().setFeedback(result);
					afterBuildingAction(result, rankBefore);
				} else {
					view.getWorldPanel().setFeedback(building.decline(player));
				}
			}
		}
		if (model != null) {
			refreshWorld();
		}
	}

	/**
	 * Handles screen transitions and notifications after a building action completes.
	 *
	 * @param result     feedback returned by the building action
	 * @param rankBefore star rank before the action ran
	 */
	private void afterBuildingAction(String result, int rankBefore) {
		if (model.isInFactory()) {
			view.getFactoryPanel().setFeedback("Select tiles (or Select All), then press Pick Up Selected. "
					+ "Tiles showing -- are empty.");
			refreshFactory();
			view.showCard(GameView.FACTORY);
		} else if (model.isGameOver()) {
			endGame("Congratulations!", "CONGRATULATIONS, " + model.getPlayer().getName()
					+ "! You are a 5-star courier and every order has been delivered.");
		} else if (model.getPlayer().getStarRank() > rankBefore) {
			view.showMessage("Rank up!", result);
		}
	}

	/**
	 * Picks up all currently selected candy tiles in the factory screen.
	 */
	public void pickUp() {
		if (model != null && model.isInFactory()) {
			ArrayList<int[]> tiles = view.getFactoryPanel().getSelectedTiles();
			String result = model.pickUpCandies(tiles);
			refreshFactory();
			view.getFactoryPanel().setFeedback(result);
		}
	}

	/**
	 * Leaves the active factory and switches back to the world map screen.
	 */
	public void exitFactory() {
		if (model != null && model.isInFactory()) {
			view.getWorldPanel().setFeedback(model.exitFactory());
			refreshWorld();
			view.showCard(GameView.WORLD);
		}
	}

	/**
	 * Opens the Search Candies screen.
	 */
	public void showSearch() {
		if (model != null) {
			view.getSearchPanel().setResult("");
			view.getSearchPanel().setFeedback("Choose a candy type (and flavor), then press Search.");
			updateFlavorChoice();
			view.showCard(GameView.SEARCH);
		}
	}

	/**
	 * Enables or disables the flavor dropdown depending on the selected candy type.
	 */
	public void updateFlavorChoice() {
		String type = view.getSearchPanel().getSelectedType();
		view.getSearchPanel().setFlavorEnabled(type.isEmpty() || Candy.typeHasFlavors(type));
	}

	/**
	 * Runs the candy search and displays matching unlocked factories.
	 */
	public void search() {
		if (model != null) {
			String type = view.getSearchPanel().getSelectedType();
			String flavor = Candy.NO_FLAVOR;
			String shown = type;
			if (Candy.typeHasFlavors(type)) {
				String choice = view.getSearchPanel().getSelectedFlavor();
				if (choice.equals(ANY_FLAVOR_CHOICE)) {
					flavor = Candy.ANY_FLAVOR;
					shown = type + " (any flavor)";
				} else {
					flavor = choice;
					shown = new Candy(type, flavor).toString();
				}
			}
			ArrayList<Factory> found = model.searchCandy(type, flavor);
			StringBuilder text = new StringBuilder("Factories that produce " + shown + ":");
			if (found.isEmpty()) {
				text.append("\n  No factory you have unlocked produces this candy yet.");
			}
			for (int i = 0; i < found.size(); i++) {
				Factory f = found.get(i);
				text.append("\n  - ").append(f.getName()).append(" at ")
						.append(GameModel.formatPosition(f.getX(), f.getY()));
			}
			view.getSearchPanel().setResult(text.toString());
			view.getSearchPanel().setFeedback("Found " + found.size() + " factory(ies).");
		}
	}

	/**
	 * Populates and opens the View Orders screen.
	 */
	public void showOrders() {
		if (model != null) {
			ArrayList<House> houses = model.getWorld().getHouses();
			StringBuilder text = new StringBuilder();
			for (int i = 0; i < houses.size(); i++) {
				House h = houses.get(i);
				text.append(h.getName()).append(" at ").append(GameModel.formatPosition(h.getX(), h.getY()))
						.append("   Reward: ").append(h.getXpReward()).append(" XP")
						.append(h.isDelivered() ? "   [DELIVERED]" : "").append("\n");
				ArrayList<OrderItem> order = h.getOrder();
				for (int j = 0; j < order.size(); j++) {
					text.append("    - ").append(order.get(j)).append("\n");
				}
				text.append("\n");
			}
			text.append("Delivered ").append(model.getWorld().countDelivered()).append(" of ")
					.append(houses.size()).append(" orders.");
			view.getOrdersPanel().setReport(text.toString());
			view.getOrdersPanel().setFeedback("New houses appear here when the world expands.");
			view.showCard(GameView.ORDERS);
		}
	}

	/**
	 * Refreshes and displays the Inventory screen.
	 */
	public void showInventory() {
		if (model != null) {
			refreshInventory();
			view.getInventoryPanel().setFeedback("Select a candy and a quantity, then press Discard.");
			view.showCard(GameView.INVENTORY);
		}
	}

	/**
	 * Discards the selected candy kind and quantity from the player's inventory.
	 */
	public void discard() {
		if (model != null) {
			int index = view.getInventoryPanel().getSelectedIndex();
			int quantity = view.getInventoryPanel().getQuantity();
			String result = model.discardCandies(index, quantity);
			refreshInventory();
			view.getInventoryPanel().setFeedback(result);
		}
	}

	/**
	 * Displays the Player Info screen with current stats.
	 */
	public void showPlayerInfo() {
		if (model != null) {
			view.getPlayerInfoPanel().setReport(buildStats());
			view.getPlayerInfoPanel().setFeedback("Your stats are saved to the leaderboard when you quit.");
			view.showCard(GameView.PLAYER_INFO);
		}
	}

	/**
	 * Asks for confirmation to quit, then saves stats and ends the current game.
	 */
	public void quitGame() {
		if (model != null && view.confirm("Are you sure you want to quit? Your stats will be "
				+ "recorded on the leaderboard.")) {
			endGame("Final stats", "Thanks for playing, " + model.getPlayer().getName() + "!");
		}
	}

	/**
	 * Records the game on the leaderboard, shows the final summary dialog,
	 * clears the active session, and switches to the leaderboard screen.
	 *
	 * @param title dialog title
	 * @param intro opening line of the dialog
	 */
	private void endGame(String title, String intro) {
		boolean saved = model.recordToLeaderboard();
		String note = saved ? "Your record was saved to the leaderboard."
				: "Warning: the leaderboard file could not be saved.";
		view.showMessage(title, intro + "\n\n" + buildStats() + "\n\n" + note);
		model = null;
		traveling = false;
		showLeaderboard();
		view.getLeaderboardPanel().setFeedback(note);
	}

	/**
	 * Loads the sorted leaderboard entries into the table and opens the leaderboard screen.
	 */
	public void showLeaderboard() {
		ArrayList<LeaderboardEntry> entries = leaderboard.getEntries();
		Object[][] rows = new Object[entries.size()][5];
		for (int i = 0; i < entries.size(); i++) {
			LeaderboardEntry e = entries.get(i);
			rows[i][0] = leaderboard.getPlace(i);
			rows[i][1] = e.getName();
			rows[i][2] = e.getStarRank() + "-star";
			rows[i][3] = e.getDaysSpent();
			rows[i][4] = e.getTotalSteps();
		}
		view.getLeaderboardPanel().setRows(rows);
		view.getLeaderboardPanel().setFilePath(leaderboard.getFilePath());
		view.getLeaderboardPanel().setFeedback(entries.isEmpty() ? "No games recorded yet."
				: entries.size() + " record(s).");
		view.showCard(GameView.LEADERBOARD);
	}

	/**
	 * Navigates back to the world screen during an active game, or to the start screen otherwise.
	 */
	public void goBack() {
		if (model != null) {
			refreshWorld();
			view.showCard(GameView.WORLD);
		} else {
			view.showCard(GameView.START);
		}
	}

	/**
	 * Formats the player's current stats for display.
	 *
	 * @return formatted stats block
	 */
	private String buildStats() {
		Player p = model.getPlayer();
		String next = p.getStarRank() >= Rank.MAX_RANK ? "- (highest rank)" : String.valueOf(p.getXpToNextRank());
		return "Player name                      : " + p.getName()
				+ "\nTotal XP                         : " + p.getXp()
				+ "\nXP needed to reach the next rank : " + next
				+ "\nStar rank                        : " + p.getStarRank() + "-star"
				+ "\nTotal steps traveled             : " + p.getStepsTaken()
				+ "\nDay number                       : " + p.getDayNumber();
	}

	/**
	 * Synchronizes the world panel's map, status labels, and control states with the model.
	 */
	private void refreshWorld() {
		World world = model.getWorld();
		Player p = model.getPlayer();
		int size = world.getMapSize();
		String[][] labels = new String[size][size];
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				labels[row][col] = "";
			}
		}
		ArrayList<Building> buildings = world.getBuildings();
		for (int i = 0; i < buildings.size(); i++) {
			Building b = buildings.get(i);
			labels[b.getY()][b.getX()] = b.getMapLabel();
		}
		WorldPanel panel = view.getWorldPanel();
		panel.setMap(labels, p.getY(), p.getX());
		int next = p.getStarRank() >= Rank.MAX_RANK ? -1 : p.getXpToNextRank();
		panel.setStatus(p.getName(), p.getDayNumber(), p.getStarRank(), p.getXp(), next,
				p.getStepsTaken(), p.getInventorySize(), p.getInventoryCapacity(),
				GameModel.formatPosition(p.getX(), p.getY()));
		panel.setTravelMode(traveling, p.canMoveDiagonally());
		Building here = model.getBuildingHere();
		panel.setVisitEnabled(traveling && here != null && here.hasEvent());
		view.setTitle("Candy Courier - " + p.getName() + " - Day " + p.getDayNumber());
	}

	/**
	 * Synchronizes the factory panel grid and info labels with the current factory.
	 */
	private void refreshFactory() {
		Factory f = model.getCurrentFactory();
		int size = f.getCurrentGridSize();
		String[][] codes = new String[size][size];
		String[][] names = new String[size][size];
		for (int row = 0; row < size; row++) {
			for (int col = 0; col < size; col++) {
				Candy c = f.getCandyAt(row, col);
				if (c != null) {
					codes[row][col] = c.getShortCode();
					names[row][col] = c.toString();
				}
			}
		}
		FactoryPanel panel = view.getFactoryPanel();
		panel.setGrid(codes, names);
		Player p = model.getPlayer();
		panel.setFactoryInfo(f.getName(), f.getProductList(), p.getInventorySize(), p.getInventoryCapacity());
	}

	/**
	 * Synchronizes the inventory panel list with grouped candy counts from the model.
	 */
	private void refreshInventory() {
		ArrayList<Candy> kinds = model.getInventoryKinds();
		String[] lines = new String[kinds.size()];
		int[] counts = new int[kinds.size()];
		for (int i = 0; i < kinds.size(); i++) {
			counts[i] = model.getPlayer().countKind(kinds.get(i));
			lines[i] = kinds.get(i) + "  x" + counts[i];
		}
		InventoryPanel panel = view.getInventoryPanel();
		panel.setItems(lines, counts);
		panel.setCapacity(model.getPlayer().getInventorySize(), model.getPlayer().getInventoryCapacity());
	}

	/**
	 * Returns the active game model, or null if no game is in progress.
	 *
	 * @return current game model or null
	 */
	public GameModel getModel() {
		return model;
	}

	/**
	 * Returns true if the player is currently in travel mode.
	 *
	 * @return travel mode state
	 */
	public boolean isTraveling() {
		return traveling;
	}
}
