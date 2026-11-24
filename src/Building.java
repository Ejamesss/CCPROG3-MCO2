/**
 * Base class for buildings placed on the world map (factories, houses, and the player's home).
 * Subclasses define their map label and what happens when the player lands on them.
 */
public abstract class Building {
	// Column index on the world map.
	protected int x;

	// Row index on the world map.
	protected int y;

	// Star rank when this building is unlocked.
	protected int introRank;

	/**
	 * Initializes a building at the given coordinates and unlock rank.
	 *
	 * @param x         column on the map
	 * @param y         row on the map
	 * @param introRank rank at which the building appears
	 */
	public Building(int x, int y, int introRank) {
		this.x = x;
		this.y = y;
		this.introRank = introRank;
	}

	/**
	 * Offsets the building's coordinates when the world map expands.
	 *
	 * @param dx column offset
	 * @param dy row offset
	 */
	public void shift(int dx, int dy) {
		x += dx;
		y += dy;
	}

	/**
	 * Checks whether this building is located at the given coordinates.
	 *
	 * @param col column index
	 * @param row row index
	 * @return true if the building is at (col, row)
	 */
	public boolean isAt(int col, int row) {
		return x == col && y == row;
	}

	/**
	 * Returns the building's column index.
	 *
	 * @return column index
	 */
	public int getX() {
		return x;
	}

	/**
	 * Returns the building's row index.
	 *
	 * @return row index
	 */
	public int getY() {
		return y;
	}

	/**
	 * Returns the rank at which this building appears.
	 *
	 * @return intro rank
	 */
	public int getIntroRank() {
		return introRank;
	}

	/**
	 * Returns the display name of the building.
	 *
	 * @return building name
	 */
	public abstract String getName();

	/**
	 * Returns the short text shown on the world map tile.
	 *
	 * @return map label
	 */
	public abstract String getMapLabel();

	/**
	 * Returns true if landing on this building triggers an interaction.
	 *
	 * @return true if the building currently has an event
	 */
	public abstract boolean hasEvent();

	/**
	 * Returns the message displayed when the player lands on this building.
	 *
	 * @param player the player who arrived
	 * @return arrival message
	 */
	public abstract String getArrivalMessage(Player player);

	/**
	 * Returns the confirmation prompt for this building, or null if none should be shown.
	 *
	 * @param player the player who arrived
	 * @return prompt text, or null
	 */
	public abstract String getPrompt(Player player);

	/**
	 * Performs this building's action when the player confirms its prompt.
	 *
	 * @param game active game model
	 * @return result message
	 */
	public abstract String accept(GameModel game);

	/**
	 * Returns the feedback shown when the player declines the building's prompt.
	 *
	 * @param player the player
	 * @return decline message
	 */
	public abstract String decline(Player player);
}
