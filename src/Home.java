/**
 * The player's home tile at the center of the world map.
 * Landing here lets the player end the day and restock all factories.
 */
public class Home extends Building {
	/**
	 * Creates the home building at the given map coordinates.
	 *
	 * @param x column on the map
	 * @param y row on the map
	 */
	public Home(int x, int y) {
		super(x, y, 0);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return "Home"
	 */
	@Override
	public String getName() {
		return "Home";
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return "HOME"
	 */
	@Override
	public String getMapLabel() {
		return "HOME";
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
		return "You are at your home.";
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param player the player who arrived
	 * @return end-of-day confirmation prompt
	 */
	@Override
	public String getPrompt(Player player) {
		return "Are you ready to call it a day?";
	}

	/**
	 * Ends the current day and refreshes all factories.
	 *
	 * @param game active game model
	 * @return end-of-day result message
	 */
	@Override
	public String accept(GameModel game) {
		return game.endDay();
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param player the player
	 * @return message indicating the day continues
	 */
	@Override
	public String decline(Player player) {
		return "You decide to keep going. It is still Day " + player.getDayNumber() + ".";
	}
}
