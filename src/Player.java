import java.util.ArrayList;

/**
 * Tracks the courier's state during a game: name, position, XP, star rank,
 * steps taken, current day, and candy inventory.
 */
public class Player {
	// Courier name.
	private String name;

	// Total XP accumulated.
	private int xp;

	// Current star rank (0 to 5).
	private int starRank;

	// Current column position on the map.
	private int x;

	// Current row position on the map.
	private int y;

	// Total number of successful moves.
	private int stepsTaken;

	// Current day counter (starts at 1).
	private int dayNumber;

	// Candies currently held by the player.
	private ArrayList<Candy> inventory;

	/**
	 * Creates a new 0-star player starting on Day 1 at the given position.
	 *
	 * @param name courier name
	 * @param x    starting column
	 * @param y    starting row
	 */
	public Player(String name, int x, int y) {
		this.name = name;
		this.xp = 0;
		this.starRank = 0;
		this.x = x;
		this.y = y;
		this.stepsTaken = 0;
		this.dayNumber = 1;
		this.inventory = new ArrayList<>();
	}

	/**
	 * Returns the maximum number of candies the player can hold at their current rank.
	 *
	 * @return inventory capacity
	 */
	public int getInventoryCapacity() {
		return Rank.inventoryCapacity(starRank);
	}

	/**
	 * Checks whether the player's inventory has reached capacity.
	 *
	 * @return true if inventory is full
	 */
	public boolean isInventoryFull() {
		return inventory.size() >= getInventoryCapacity();
	}

	/**
	 * Adds a candy to the inventory if it is not null and there is space.
	 *
	 * @param candy candy to add
	 * @return true if the candy was added
	 */
	public boolean addCandy(Candy candy) {
		boolean added = false;
		if (candy != null && !isInventoryFull()) {
			inventory.add(candy);
			added = true;
		}
		return added;
	}

	/**
	 * Removes the exact candy instances in the given list from the inventory.
	 *
	 * @param candies list of candy objects to remove
	 * @return number of candies removed
	 */
	public int removeCandies(ArrayList<Candy> candies) {
		int removedCount = 0;
		for (int i = 0; i < candies.size(); i++) {
			Candy target = candies.get(i);
			boolean removed = false;
			for (int j = 0; j < inventory.size() && !removed; j++) {
				if (inventory.get(j) == target) {
					inventory.remove(j);
					removed = true;
					removedCount++;
				}
			}
		}
		return removedCount;
	}

	/**
	 * Discards up to the specified number of candies matching the given kind.
	 *
	 * @param kind     candy kind to discard
	 * @param quantity maximum number to remove
	 * @return number of candies discarded
	 */
	public int discardCandies(Candy kind, int quantity) {
		int discarded = 0;
		for (int i = 0; i < inventory.size() && discarded < quantity; ) {
			if (inventory.get(i).isSameKind(kind)) {
				inventory.remove(i);
				discarded++;
			} else {
				i++;
			}
		}
		return discarded;
	}

	/**
	 * Counts how many candies of the given kind are in the inventory.
	 *
	 * @param kind candy kind to count
	 * @return number of matching candies
	 */
	public int countKind(Candy kind) {
		int count = 0;
		for (int i = 0; i < inventory.size(); i++) {
			if (inventory.get(i).isSameKind(kind)) {
				count++;
			}
		}
		return count;
	}

	/**
	 * Moves the player by the given delta and increments the step counter.
	 *
	 * @param deltaX column delta (-1, 0, or 1)
	 * @param deltaY row delta (-1, 0, or 1)
	 */
	public void move(int deltaX, int deltaY) {
		this.x += deltaX;
		this.y += deltaY;
		this.stepsTaken++;
	}

	/**
	 * Shifts the player's coordinates during world expansion without counting a step.
	 *
	 * @param dx column offset
	 * @param dy row offset
	 */
	public void shift(int dx, int dy) {
		this.x += dx;
		this.y += dy;
	}

	/**
	 * Checks whether the player has unlocked diagonal movement.
	 *
	 * @return true at rank 3 or higher
	 */
	public boolean canMoveDiagonally() {
		return Rank.allowsDiagonal(starRank);
	}

	/**
	 * Adds XP to the player and updates the star rank if a new threshold is reached.
	 *
	 * @param amount XP to add
	 * @return true if the player's star rank increased
	 */
	public boolean addXp(int amount) {
		boolean rankedUp = false;
		if (amount > 0) {
			this.xp += amount;
			int newRank = Rank.fromXp(this.xp);
			if (newRank > starRank) {
				starRank = newRank;
				rankedUp = true;
			}
		}
		return rankedUp;
	}

	/**
	 * Returns how much more XP is needed to reach the next star rank.
	 *
	 * @return remaining XP, or 0 if already at max rank
	 */
	public int getXpToNextRank() {
		int needed = 0;
		if (starRank < Rank.MAX_RANK) {
			needed = Rank.xpRequired(starRank + 1) - xp;
		}
		return needed;
	}

	/**
	 * Advances the day counter by one.
	 */
	public void incrementDay() {
		this.dayNumber++;
	}

	/**
	 * Returns the player's name.
	 *
	 * @return courier name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns the player's total XP.
	 *
	 * @return total XP
	 */
	public int getXp() {
		return xp;
	}

	/**
	 * Returns the player's star rank.
	 *
	 * @return star rank (0 to 5)
	 */
	public int getStarRank() {
		return starRank;
	}

	/**
	 * Returns the player's current column.
	 *
	 * @return column index
	 */
	public int getX() {
		return x;
	}

	/**
	 * Returns the player's current row.
	 *
	 * @return row index
	 */
	public int getY() {
		return y;
	}

	/**
	 * Returns the total steps taken so far.
	 *
	 * @return step count
	 */
	public int getStepsTaken() {
		return stepsTaken;
	}

	/**
	 * Returns the current day number.
	 *
	 * @return day number
	 */
	public int getDayNumber() {
		return dayNumber;
	}

	/**
	 * Returns the number of candies currently in the inventory.
	 *
	 * @return inventory size
	 */
	public int getInventorySize() {
		return inventory.size();
	}

	/**
	 * Returns a shallow copy of the inventory list.
	 *
	 * @return list of candies carried
	 */
	public ArrayList<Candy> getInventory() {
		return new ArrayList<>(inventory);
	}
}
