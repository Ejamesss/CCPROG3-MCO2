import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Manages the sorted list of leaderboard records and handles loading/saving
 * them to a pipe-delimited text file.
 */
public class Leaderboard {
	// Default file name used for storing leaderboard records.
	public static final String DEFAULT_FILE = "leaderboard.txt";

	// Path to the leaderboard text file.
	private String filePath;

	// Sorted list of leaderboard entries.
	private ArrayList<LeaderboardEntry> entries;

	/**
	 * Creates a leaderboard backed by the given file and loads existing records.
	 *
	 * @param filePath path to the leaderboard file
	 */
	public Leaderboard(String filePath) {
		this.filePath = filePath;
		this.entries = new ArrayList<>();
		load();
	}

	/**
	 * Loads records from the leaderboard file, skipping comments and malformed lines.
	 *
	 * @return true if the file was found and read successfully
	 */
	public boolean load() {
		boolean loaded = false;
		entries.clear();
		File file = new File(filePath);
		if (file.exists()) {
			try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
				String line = reader.readLine();
				while (line != null) {
					LeaderboardEntry entry = LeaderboardEntry.fromFileLine(line);
					if (entry != null) {
						entries.add(entry);
					}
					line = reader.readLine();
				}
				loaded = true;
			} catch (IOException e) {
				loaded = false;
			}
		}
		Collections.sort(entries);
		return loaded;
	}

	/**
	 * Writes all records in memory to the leaderboard file in sorted order.
	 *
	 * @return true if the file was written without error
	 */
	public boolean save() {
		boolean saved = false;
		try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
			writer.println("# Candy Courier leaderboard: name|star rank|days spent|total steps");
			for (int i = 0; i < entries.size(); i++) {
				writer.println(entries.get(i).toFileLine());
			}
			saved = true;
		} catch (IOException e) {
			saved = false;
		}
		return saved;
	}

	/**
	 * Adds a record to the leaderboard and re-sorts the list.
	 *
	 * @param entry record to add
	 * @return true if added (false if null)
	 */
	public boolean addEntry(LeaderboardEntry entry) {
		boolean added = false;
		if (entry != null) {
			entries.add(entry);
			Collections.sort(entries);
			added = true;
		}
		return added;
	}

	/**
	 * Computes the 1-based ranking place for the entry at the given index,
	 * giving tied records the same place number.
	 *
	 * @param index index in the sorted entry list
	 * @return 1-based place, or -1 if index is out of range
	 */
	public int getPlace(int index) {
		int place = -1;
		if (index >= 0 && index < entries.size()) {
			int tiedBefore = 0;
			for (int i = 0; i < index; i++) {
				if (entries.get(i).isTiedWith(entries.get(index))) {
					tiedBefore++;
				}
			}
			place = index + 1 - tiedBefore;
		}
		return place;
	}

	/**
	 * Returns the number of stored records.
	 *
	 * @return entry count
	 */
	public int size() {
		return entries.size();
	}

	/**
	 * Returns a copy of the sorted entry list.
	 *
	 * @return list of entries
	 */
	public ArrayList<LeaderboardEntry> getEntries() {
		return new ArrayList<>(entries);
	}

	/**
	 * Returns the path of the backing leaderboard file.
	 *
	 * @return file path
	 */
	public String getFilePath() {
		return filePath;
	}
}
