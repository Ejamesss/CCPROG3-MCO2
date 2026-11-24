/**
 * Stores a single completed or quit game record for the leaderboard.
 * Entries sort by highest star rank first, then fewest days spent, then fewest steps.
 */
public class LeaderboardEntry implements Comparable<LeaderboardEntry> {
	// Field delimiter used when saving to text files.
	public static final String SEPARATOR = "|";

	// Courier name.
	private String name;

	// Star rank reached.
	private int starRank;

	// Number of days spent.
	private int daysSpent;

	// Total steps taken.
	private int totalSteps;

	/**
	 * Creates a leaderboard entry. Any "|" characters in the name are replaced with "/".
	 *
	 * @param name       courier name
	 * @param starRank   star rank reached (0 to 5)
	 * @param daysSpent  days spent (at least 1)
	 * @param totalSteps total steps taken
	 */
	public LeaderboardEntry(String name, int starRank, int daysSpent, int totalSteps) {
		this.name = name.replace(SEPARATOR, "/").trim();
		this.starRank = starRank;
		this.daysSpent = daysSpent;
		this.totalSteps = totalSteps;
	}

	/**
	 * Compares this entry with another for leaderboard ranking.
	 *
	 * @param other entry to compare against
	 * @return negative if this entry ranks higher, positive if lower, 0 if tied
	 */
	@Override
	public int compareTo(LeaderboardEntry other) {
		int result = Integer.compare(other.starRank, this.starRank);
		if (result == 0) {
			result = Integer.compare(this.daysSpent, other.daysSpent);
		}
		if (result == 0) {
			result = Integer.compare(this.totalSteps, other.totalSteps);
		}
		return result;
	}

	/**
	 * Returns true if both entries have the same rank, days spent, and total steps.
	 *
	 * @param other entry to compare against
	 * @return true if tied
	 */
	public boolean isTiedWith(LeaderboardEntry other) {
		return compareTo(other) == 0;
	}

	/**
	 * Formats this entry as a delimited line for saving to the leaderboard file.
	 *
	 * @return formatted file line
	 */
	public String toFileLine() {
		return name + SEPARATOR + starRank + SEPARATOR + daysSpent + SEPARATOR + totalSteps;
	}

	/**
	 * Parses a leaderboard entry from a line in the leaderboard file.
	 *
	 * @param line line formatted as name|stars|days|steps
	 * @return parsed entry, or null if the line is blank, a comment, or invalid
	 */
	public static LeaderboardEntry fromFileLine(String line) {
		LeaderboardEntry entry = null;
		if (line != null && !line.trim().isEmpty() && !line.trim().startsWith("#")) {
			String[] parts = line.split("\\" + SEPARATOR);
			if (parts.length == 4 && !parts[0].trim().isEmpty()) {
				try {
					int stars = Integer.parseInt(parts[1].trim());
					int days = Integer.parseInt(parts[2].trim());
					int steps = Integer.parseInt(parts[3].trim());
					if (stars >= 0 && stars <= Rank.MAX_RANK && days >= 1 && steps >= 0) {
						entry = new LeaderboardEntry(parts[0].trim(), stars, days, steps);
					}
				} catch (NumberFormatException e) {
					entry = null;
				}
			}
		}
		return entry;
	}

	/**
	 * Returns the courier name.
	 *
	 * @return courier name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns the star rank reached.
	 *
	 * @return star rank
	 */
	public int getStarRank() {
		return starRank;
	}

	/**
	 * Returns the days spent.
	 *
	 * @return days spent
	 */
	public int getDaysSpent() {
		return daysSpent;
	}

	/**
	 * Returns the total steps taken.
	 *
	 * @return total steps
	 */
	public int getTotalSteps() {
		return totalSteps;
	}

	/**
	 * Returns a readable summary of this entry.
	 *
	 * @return formatted entry summary
	 */
	@Override
	public String toString() {
		return name + " - " + starRank + "-star, " + daysSpent + " days, " + totalSteps + " steps";
	}
}
