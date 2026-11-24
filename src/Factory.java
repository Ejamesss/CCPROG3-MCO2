import java.util.ArrayList;

/**
 * Represents a candy factory on the world map. Each factory produces a fixed set
 * of candies on a square grid that restocks whenever a new day starts.
 */
public class Factory extends Building {
	// Maximum side length of a factory candy grid.
	private static final int MAX_GRID = 10;

	// Factory number (1 to 10).
	private int id;

	// Candy kinds produced by this factory.
	private ArrayList<Candy> allowedCandies;

	// Grid of available candies (null indicates an empty slot).
	private Candy[][] grid;

	// Active grid dimension based on current rank.
	private int currentGridSize;

	/**
	 * Constructs a factory with an empty candy grid.
	 *
	 * @param id        factory number
	 * @param x         column on the map
	 * @param y         row on the map
	 * @param introRank rank at which the factory unlocks
	 * @param gridSize  initial grid side length
	 */
	public Factory(int id, int x, int y, int introRank, int gridSize) {
		super(x, y, introRank);
		this.id = id;
		this.currentGridSize = gridSize;
		this.allowedCandies = new ArrayList<>();
		this.grid = new Candy[MAX_GRID][MAX_GRID];
	}

	/**
	 * Adds a single candy type and flavor to this factory's product list.
	 *
	 * @param type   candy type
	 * @param flavor candy flavor, or Candy.NO_FLAVOR
	 */
	public void addAllowedCandy(String type, String flavor) {
		allowedCandies.add(new Candy(type, flavor));
	}

	/**
	 * Adds a candy type with multiple flavors to this factory's product list.
	 *
	 * @param type    candy type
	 * @param flavors array of flavors produced
	 */
	public void addAllowedCandy(String type, String[] flavors) {
		for (int i = 0; i < flavors.length; i++) {
			addAllowedCandy(type, flavors[i]);
		}
	}

	/**
	 * Fills every tile in the active grid with a random candy from the allowed list.
	 */
	public void refreshGrid() {
		if (!allowedCandies.isEmpty()) {
			for (int row = 0; row < currentGridSize; row++) {
				for (int col = 0; col < currentGridSize; col++) {
					int pick = (int) (Math.random() * allowedCandies.size());
					Candy template = allowedCandies.get(pick);
					grid[row][col] = new Candy(template.getType(), template.getFlavor());
				}
			}
		}
	}

	/**
	 * Removes and returns the candy at the given grid slot.
	 *
	 * @param row grid row (0-based)
	 * @param col grid column (0-based)
	 * @return the removed candy, or null if empty or out of bounds
	 */
	public Candy pickupCandy(int row, int col) {
		Candy picked = null;
		if (isInsideGrid(row, col)) {
			picked = grid[row][col];
			grid[row][col] = null;
		}
		return picked;
	}

	/**
	 * Returns the candy at the given grid slot without removing it.
	 *
	 * @param row grid row (0-based)
	 * @param col grid column (0-based)
	 * @return the candy at that slot, or null if empty or out of bounds
	 */
	public Candy getCandyAt(int row, int col) {
		Candy candy = null;
		if (isInsideGrid(row, col)) {
			candy = grid[row][col];
		}
		return candy;
	}

	/**
	 * Returns true if the coordinates fall inside the current grid bounds.
	 *
	 * @param row grid row
	 * @param col grid column
	 * @return true if within bounds
	 */
	public boolean isInsideGrid(int row, int col) {
		return row >= 0 && row < currentGridSize && col >= 0 && col < currentGridSize;
	}

	/**
	 * Counts how many candies remain on the grid.
	 *
	 * @return count of non-empty tiles
	 */
	public int countCandies() {
		int count = 0;
		for (int row = 0; row < currentGridSize; row++) {
			for (int col = 0; col < currentGridSize; col++) {
				if (grid[row][col] != null) {
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * Checks whether this factory can produce a candy matching the given type and flavor.
	 *
	 * @param type   candy type
	 * @param flavor candy flavor, Candy.NO_FLAVOR, or Candy.ANY_FLAVOR
	 * @return true if any allowed candy matches
	 */
	public boolean produces(String type, String flavor) {
		boolean found = false;
		for (int i = 0; i < allowedCandies.size() && !found; i++) {
			found = allowedCandies.get(i).matches(type, flavor);
		}
		return found;
	}

	/**
	 * Returns a comma-separated string of all candies this factory produces.
	 *
	 * @return product list string
	 */
	public String getProductList() {
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < allowedCandies.size(); i++) {
			if (i > 0) {
				text.append(", ");
			}
			text.append(allowedCandies.get(i));
		}
		return text.toString();
	}

	/**
	 * Returns the factory ID number.
	 *
	 * @return factory id
	 */
	public int getId() {
		return id;
	}

	/**
	 * Returns the current grid side length.
	 *
	 * @return current grid size
	 */
	public int getCurrentGridSize() {
		return currentGridSize;
	}

	/**
	 * Updates the active grid side length. Newly opened slots remain empty until refreshed.
	 *
	 * @param newSize new grid side length (1 to 10)
	 */
	public void setCurrentGridSize(int newSize) {
		if (newSize >= 1 && newSize <= MAX_GRID) {
			this.currentGridSize = newSize;
		}
	}

	/**
	 * Returns a copy of this factory's allowed candy list.
	 *
	 * @return list of allowed candies
	 */
	public ArrayList<Candy> getAllowedCandies() {
		return new ArrayList<>(allowedCandies);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return "Factory " followed by the id
	 */
	@Override
	public String getName() {
		return "Factory " + id;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return "F" followed by the id
	 */
	@Override
	public String getMapLabel() {
		return "F" + id;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return true
	 */
	@Override
	public boolean hasEvent() {
		return true;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param player the player who arrived
	 * @return arrival message
	 */
	@Override
	public String getArrivalMessage(Player player) {
		return "You arrived at " + getName() + ".";
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param player the player who arrived
	 * @return prompt asking to enter the factory
	 */
	@Override
	public String getPrompt(Player player) {
		return "Enter " + getName() + "?";
	}

	/**
	 * Enters this factory in the active game.
	 *
	 * @param game active game model
	 * @return feedback message
	 */
	@Override
	public String accept(GameModel game) {
		return game.enterFactory(this);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param player the player
	 * @return message indicating the player stayed outside
	 */
	@Override
	public String decline(Player player) {
		return "You stay outside " + getName() + ". You can keep traveling.";
	}
}
