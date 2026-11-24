/**
 * Lookup tables and helper methods for star ranks, XP thresholds,
 * world dimensions, factory grid sizes, and inventory capacity.
 */
public class Rank {
	// Maximum star rank.
	public static final int MAX_RANK = 5;

	// Total XP needed for each star rank.
	private static final int[] XP_THRESHOLDS = {0, 100, 500, 1400, 3000, 5500};

	// World map side length per rank.
	private static final int[] WORLD_SIZES = {7, 9, 11, 13, 15, 15};

	// Factory candy grid side length per rank.
	private static final int[] FACTORY_GRID_SIZES = {6, 7, 8, 9, 10, 10};

	// Inventory capacity per rank.
	private static final int[] INVENTORY_CAPACITIES = {20, 40, 60, 80, 100, 100};

	// Prevents instantiation.
	private Rank() {
	}

	/**
	 * Computes the star rank corresponding to a total XP amount.
	 *
	 * @param xp total XP earned
	 * @return star rank from 0 to MAX_RANK
	 */
	public static int fromXp(int xp) {
		int rank = 0;
		for (int i = 1; i <= MAX_RANK; i++) {
			if (xp >= XP_THRESHOLDS[i]) {
				rank = i;
			}
		}
		return rank;
	}

	/**
	 * Returns the XP needed to reach the given rank.
	 *
	 * @param rank star rank
	 * @return XP threshold, or -1 if rank is invalid
	 */
	public static int xpRequired(int rank) {
		int result = -1;
		if (isValid(rank)) {
			result = XP_THRESHOLDS[rank];
		}
		return result;
	}

	/**
	 * Returns the world map size for the given rank.
	 *
	 * @param rank star rank
	 * @return map side length, or -1 if rank is invalid
	 */
	public static int worldSize(int rank) {
		int result = -1;
		if (isValid(rank)) {
			result = WORLD_SIZES[rank];
		}
		return result;
	}

	/**
	 * Returns the factory grid size for the given rank.
	 *
	 * @param rank star rank
	 * @return grid side length, or -1 if rank is invalid
	 */
	public static int factoryGridSize(int rank) {
		int result = -1;
		if (isValid(rank)) {
			result = FACTORY_GRID_SIZES[rank];
		}
		return result;
	}

	/**
	 * Returns the inventory capacity for the given rank.
	 *
	 * @param rank star rank
	 * @return candy capacity, or -1 if rank is invalid
	 */
	public static int inventoryCapacity(int rank) {
		int result = -1;
		if (isValid(rank)) {
			result = INVENTORY_CAPACITIES[rank];
		}
		return result;
	}

	/**
	 * Returns true if diagonal movement is unlocked at the given rank.
	 *
	 * @param rank star rank
	 * @return true for rank 3 and above
	 */
	public static boolean allowsDiagonal(int rank) {
		return rank >= 3;
	}

	/**
	 * Checks whether a rank index is within the valid range.
	 *
	 * @param rank star rank
	 * @return true if between 0 and MAX_RANK inclusive
	 */
	private static boolean isValid(int rank) {
		return rank >= 0 && rank <= MAX_RANK;
	}
}
