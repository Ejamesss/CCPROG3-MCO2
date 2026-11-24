import java.util.ArrayList;

/**
 * Core game state and rules for a session of Candy Courier.
 * Coordinates player movement, factory visits, candy pickup/discard,
 * deliveries, rank-ups, day transitions, and leaderboard recording.
 */
public class GameModel {
	// Game world map and buildings.
	private World world;

	// Active courier player.
	private Player player;

	// Factory currently entered by the player, or null when on the world map.
	private Factory currentFactory;

	// Shared leaderboard instance for saving game results.
	private Leaderboard leaderboard;

	// Flag indicating whether the player has won the game.
	private boolean gameOver;

	// Flag preventing duplicate leaderboard entries for the same session.
	private boolean recorded;

	/**
	 * Initializes a new game with a 0-star world and the player starting at home on Day 1.
	 *
	 * @param playerName  courier name
	 * @param leaderboard leaderboard used to record the final result
	 */
	public GameModel(String playerName, Leaderboard leaderboard) {
		this.world = new World();
		this.player = new Player(playerName, world.getHome().getX(), world.getHome().getY());
		this.leaderboard = leaderboard;
		this.currentFactory = null;
		this.gameOver = false;
		this.recorded = false;
	}

	/**
	 * Returns true if moving by (dx, dy) is valid from the player's current position.
	 *
	 * @param dx column step (-1, 0, or 1)
	 * @param dy row step (-1, 0, or 1)
	 * @return true if the move is allowed
	 */
	public boolean canMove(int dx, int dy) {
		return getMoveError(dx, dy) == null;
	}

	/**
	 * Validates a movement step and returns an error message if it cannot be made.
	 *
	 * @param dx column step
	 * @param dy row step
	 * @return error message if invalid, or null if allowed
	 */
	public String getMoveError(int dx, int dy) {
		String error = null;
		if (Math.abs(dx) > 1 || Math.abs(dy) > 1 || (dx == 0 && dy == 0)) {
			error = "Move failed: that is not a valid direction.";
		} else if (dx != 0 && dy != 0 && !player.canMoveDiagonally()) {
			error = "Move failed: diagonal movement unlocks at 3-star rank.";
		} else if (!world.isValidPosition(player.getX() + dx, player.getY() + dy)) {
			error = "Move failed: that is the edge of the world. You stay at "
					+ formatPosition(player.getX(), player.getY()) + ".";
		}
		return error;
	}

	/**
	 * Moves the player by one tile if the direction is valid.
	 *
	 * @param dx column step (-1, 0, or 1)
	 * @param dy row step (-1, 0, or 1)
	 * @return feedback message with the new position or failure reason
	 */
	public String move(int dx, int dy) {
		String message = getMoveError(dx, dy);
		if (message == null) {
			player.move(dx, dy);
			message = "You moved to " + formatPosition(player.getX(), player.getY())
					+ ". Total steps: " + player.getStepsTaken() + ".";
		}
		return message;
	}

	/**
	 * Returns the building at the player's current tile, or null if empty.
	 *
	 * @return building on the player's tile, or null
	 */
	public Building getBuildingHere() {
		return world.getBuildingAt(player.getX(), player.getY());
	}

	/**
	 * Enters the specified factory if the player is standing on its tile.
	 *
	 * @param factory factory to enter
	 * @return status or error message
	 */
	public String enterFactory(Factory factory) {
		String message;
		if (factory == null || !factory.isAt(player.getX(), player.getY())) {
			message = "Error: you can only enter a factory you are standing on.";
		} else {
			currentFactory = factory;
			message = "You entered " + factory.getName() + ".";
		}
		return message;
	}

	/**
	 * Exits the current factory back to the world map.
	 *
	 * @return status or error message
	 */
	public String exitFactory() {
		String message;
		if (currentFactory == null) {
			message = "Error: you are not inside a factory.";
		} else {
			message = "You leave " + currentFactory.getName() + " and stay on the same tile.";
			currentFactory = null;
		}
		return message;
	}

	/**
	 * Picks up candies from the given list of {row, col} tiles in the active factory.
	 * Stops early if the player's inventory fills up.
	 *
	 * @param tiles list of {row, col} grid positions (0-based)
	 * @return summary of picked candies and any errors
	 */
	public String pickUpCandies(ArrayList<int[]> tiles) {
		StringBuilder errors = new StringBuilder();
		ArrayList<Candy> gained = new ArrayList<>();
		if (currentFactory == null) {
			errors.append("Error: you are not inside a factory.");
		} else if (tiles == null || tiles.isEmpty()) {
			errors.append("Error: select at least one tile to pick up.");
		} else {
			boolean full = false;
			for (int i = 0; i < tiles.size() && !full; i++) {
				int row = tiles.get(i)[0];
				int col = tiles.get(i)[1];
				String tile = "(" + (row + 1) + ", " + (col + 1) + ")";
				if (!currentFactory.isInsideGrid(row, col)) {
					errors.append("\nError: tile ").append(tile).append(" is outside the grid.");
				} else if (currentFactory.getCandyAt(row, col) == null) {
					errors.append("\nError: tile ").append(tile).append(" is empty.");
				} else if (player.isInventoryFull()) {
					errors.append("\nError: you don't have enough space in your inventory. Tile ")
							.append(tile).append(" and the tiles after it were left behind.");
					full = true;
				} else {
					Candy candy = currentFactory.pickupCandy(row, col);
					player.addCandy(candy);
					gained.add(candy);
				}
			}
		}
		StringBuilder text = new StringBuilder();
		if (gained.isEmpty()) {
			text.append("You did not pick up any candy.");
		} else {
			text.append("You picked up the following candies:");
			for (int i = 0; i < gained.size(); i++) {
				text.append("\n  - ").append(gained.get(i));
			}
		}
		text.append(errors);
		text.append("\nInventory: ").append(player.getInventorySize()).append("/")
				.append(player.getInventoryCapacity());
		return text.toString();
	}

	/**
	 * Attempts to deliver the order for the given house if the player is standing on it
	 * and holds all required candies. Updates XP, rank, world expansion, and win state.
	 *
	 * @param house target house
	 * @return delivery summary or error message
	 */
	public String deliver(House house) {
		String message;
		if (house == null || !house.isAt(player.getX(), player.getY())) {
			message = "Error: you can only deliver to the house you are standing on.";
		} else if (house.isDelivered()) {
			message = "Error: " + house.getName() + " already received its order.";
		} else {
			ArrayList<Candy> given = house.selectCandiesForDelivery(player.getInventory());
			if (given == null) {
				message = "You do not have enough candy to make this delivery.";
			} else {
				player.removeCandies(given);
				house.setDelivered(true);
				StringBuilder text = new StringBuilder();
				text.append("Successfully delivered order to ").append(house.getName()).append("!");
				text.append("\nCandies handed over: ").append(given.size());
				boolean rankedUp = player.addXp(house.getXpReward());
				text.append("\nYou earned ").append(house.getXpReward()).append(" XP. Total XP: ")
						.append(player.getXp()).append(".");
				if (rankedUp) {
					text.append("\n").append(rankUp());
				}
				if (isGameWon()) {
					gameOver = true;
					text.append("\nCONGRATULATIONS! You are a 5-star courier and every order is delivered.");
				}
				message = text.toString();
			}
		}
		return message;
	}

	/**
	 * Expands the world to match the player's new star rank and builds the rank-up summary.
	 *
	 * @return rank-up report text
	 */
	private String rankUp() {
		StringBuilder text = new StringBuilder();
		text.append("RANK UP! You are now a ").append(player.getStarRank()).append("-star courier!");
		while (world.getRank() < player.getStarRank()) {
			int oldSize = world.getMapSize();
			int oldFactories = world.getFactories().size();
			int oldHouses = world.getHouses().size();
			world.expand();
			if (world.getMapSize() != oldSize) {
				player.shift(1, 1);
				text.append("\nThe world expanded to ").append(world.getMapSize()).append("x")
						.append(world.getMapSize()).append(".");
			}
			ArrayList<Factory> factories = world.getFactories();
			for (int i = oldFactories; i < factories.size(); i++) {
				text.append("\nNew factory unlocked: ").append(factories.get(i).getName()).append(" at ")
						.append(formatPosition(factories.get(i).getX(), factories.get(i).getY())).append(".");
			}
			ArrayList<House> houses = world.getHouses();
			for (int i = oldHouses; i < houses.size(); i++) {
				text.append("\nNew house appeared: ").append(houses.get(i).getName()).append(" at ")
						.append(formatPosition(houses.get(i).getX(), houses.get(i).getY())).append(".");
			}
		}
		if (player.getStarRank() < Rank.MAX_RANK) {
			int grid = Rank.factoryGridSize(player.getStarRank());
			text.append("\nCandy grids are now ").append(grid).append("x").append(grid)
					.append(" (new slots fill on the next day).");
		}
		text.append("\nInventory capacity is now ").append(player.getInventoryCapacity()).append(" candies.");
		if (player.canMoveDiagonally() && world.getRank() == 3) {
			text.append("\nYou can now move diagonally!");
		}
		return text.toString();
	}

	/**
	 * Ends the current day if the player is at home, refreshing all factories
	 * and advancing the day counter.
	 *
	 * @return refresh summary or error message
	 */
	public String endDay() {
		String message;
		if (!world.getHome().isAt(player.getX(), player.getY())) {
			message = "Error: you can only call it a day at your home.";
		} else {
			world.refreshAllFactories();
			player.incrementDay();
			message = "The day ends. All factories have restocked with new candies.\nIt is now Day "
					+ player.getDayNumber() + ".";
		}
		return message;
	}

	/**
	 * Returns the distinct candy kinds currently in the player's inventory in order of appearance.
	 *
	 * @return list containing one representative candy per distinct kind
	 */
	public ArrayList<Candy> getInventoryKinds() {
		ArrayList<Candy> kinds = new ArrayList<>();
		ArrayList<Candy> inventory = player.getInventory();
		for (int i = 0; i < inventory.size(); i++) {
			boolean known = false;
			for (int j = 0; j < kinds.size() && !known; j++) {
				known = kinds.get(j).isSameKind(inventory.get(i));
			}
			if (!known) {
				kinds.add(inventory.get(i));
			}
		}
		return kinds;
	}

	/**
	 * Discards the specified quantity of one candy kind from the player's inventory.
	 *
	 * @param kindIndex index into getInventoryKinds()
	 * @param quantity  number of candies to discard
	 * @return confirmation or error message
	 */
	public String discardCandies(int kindIndex, int quantity) {
		String message;
		ArrayList<Candy> kinds = getInventoryKinds();
		if (kinds.isEmpty()) {
			message = "Error: you have nothing to discard.";
		} else if (kindIndex < 0 || kindIndex >= kinds.size()) {
			message = "Error: choose a candy to discard.";
		} else {
			Candy kind = kinds.get(kindIndex);
			int have = player.countKind(kind);
			if (quantity < 1 || quantity > have) {
				message = "Error: you can discard from 1 to " + have + " " + kind + ".";
			} else {
				int removed = player.discardCandies(kind, quantity);
				message = "You discarded " + removed + "x " + kind + ".";
			}
		}
		return message;
	}

	/**
	 * Searches unlocked factories that produce the given candy type and flavor.
	 *
	 * @param type   candy type
	 * @param flavor candy flavor, Candy.NO_FLAVOR, or Candy.ANY_FLAVOR
	 * @return matching factories
	 */
	public ArrayList<Factory> searchCandy(String type, String flavor) {
		return world.findFactoriesProducing(type, flavor);
	}

	/**
	 * Returns true when the player has reached 5-star rank and delivered all orders.
	 *
	 * @return true if win condition is met
	 */
	public boolean isGameWon() {
		return player.getStarRank() == Rank.MAX_RANK && world.allDelivered();
	}

	/**
	 * Records this game session on the leaderboard and saves to disk (at most once).
	 *
	 * @return true if recorded and saved successfully
	 */
	public boolean recordToLeaderboard() {
		boolean saved = false;
		if (!recorded && leaderboard != null) {
			leaderboard.addEntry(createLeaderboardEntry());
			recorded = true;
			saved = leaderboard.save();
		}
		return saved;
	}

	/**
	 * Creates a LeaderboardEntry snapshot from the player's current stats.
	 *
	 * @return new leaderboard entry
	 */
	public LeaderboardEntry createLeaderboardEntry() {
		return new LeaderboardEntry(player.getName(), player.getStarRank(), player.getDayNumber(),
				player.getStepsTaken());
	}

	/**
	 * Formats map coordinates as "(Row y, Col x)".
	 *
	 * @param x column index
	 * @param y row index
	 * @return formatted coordinate string
	 */
	public static String formatPosition(int x, int y) {
		return "(Row " + y + ", Col " + x + ")";
	}

	/**
	 * Returns true if the player is currently inside a factory.
	 *
	 * @return true when inside a factory
	 */
	public boolean isInFactory() {
		return currentFactory != null;
	}

	/**
	 * Returns the factory the player is currently inside, or null if outside.
	 *
	 * @return current factory or null
	 */
	public Factory getCurrentFactory() {
		return currentFactory;
	}

	/**
	 * Returns true if the game has ended in a win.
	 *
	 * @return true if game over
	 */
	public boolean isGameOver() {
		return gameOver;
	}

	/**
	 * Returns true if this session was already saved to the leaderboard.
	 *
	 * @return true if recorded
	 */
	public boolean isRecorded() {
		return recorded;
	}

	/**
	 * Returns the world instance.
	 *
	 * @return world
	 */
	public World getWorld() {
		return world;
	}

	/**
	 * Returns the player instance.
	 *
	 * @return player
	 */
	public Player getPlayer() {
		return player;
	}

	/**
	 * Returns the leaderboard instance.
	 *
	 * @return leaderboard
	 */
	public Leaderboard getLeaderboard() {
		return leaderboard;
	}
}
