import java.util.ArrayList;

/**
 * Holds the world map grid, home location, unlocked factories, and unlocked houses.
 * Handles world expansion and spawning new buildings as the player ranks up.
 */
public class World {
	// Current expansion rank of the world.
	private int rank;

	// Side length of the square world map.
	private int mapSize;

	// The player's home at the center of the map.
	private Home home;

	// List of unlocked factories.
	private ArrayList<Factory> factories;

	// List of unlocked houses.
	private ArrayList<House> houses;

	/**
	 * Initializes the 0-star 7x7 world with Home, Factories 1-2, and Houses A-C.
	 */
	public World() {
		this.rank = 0;
		this.mapSize = Rank.worldSize(0);
		this.home = new Home(mapSize / 2, mapSize / 2);
		this.factories = new ArrayList<>();
		this.houses = new ArrayList<>();
		spawnBuildings(0);
	}

	/**
	 * Expands the world to the next rank, shifts existing buildings if the map grows,
	 * updates factory grid dimensions, and spawns newly unlocked buildings.
	 *
	 * @return true if the world expanded, false if already at max rank
	 */
	public boolean expand() {
		boolean expanded = false;
		if (rank < Rank.MAX_RANK) {
			rank++;
			int oldSize = mapSize;
			mapSize = Rank.worldSize(rank);
			int shift = (mapSize != oldSize) ? 1 : 0;
			home.shift(shift, shift);
			for (int i = 0; i < factories.size(); i++) {
				factories.get(i).shift(shift, shift);
				factories.get(i).setCurrentGridSize(Rank.factoryGridSize(rank));
			}
			for (int i = 0; i < houses.size(); i++) {
				houses.get(i).shift(shift, shift);
			}
			spawnBuildings(rank);
			expanded = true;
		}
		return expanded;
	}

	/**
	 * Spawns all factories and houses unlocked at the given rank and populates
	 * the new factories' candy grids.
	 *
	 * @param atRank rank being unlocked
	 */
	private void spawnBuildings(int atRank) {
		int grid = Rank.factoryGridSize(atRank);
		String[] four = {"Ube", "Mango", "Macapuno", "Pandan"};
		String[] allFlavors = Candy.getAllFlavors();
		String[] tablea = {"Tablea"};
		String[] jackDurian = {"Jackfruit", "Durian"};
		String[] ubeMango = {"Ube", "Mango"};
		String[] macPanJackDur = {"Macapuno", "Pandan", "Jackfruit", "Durian"};
		String any = Candy.ANY_FLAVOR;
		String none = Candy.NO_FLAVOR;

		if (atRank == 0) {
			Factory f1 = newFactory(1, 6, 0, 0, grid);
			f1.addAllowedCandy("Candy Corn", none);
			f1.addAllowedCandy("Lollipop", four);
			Factory f2 = newFactory(2, 0, 6, 0, grid);
			f2.addAllowedCandy("Gummy", four);
			f2.addAllowedCandy("Marshmallow", four);

			addItems(newHouse('A', 1, 1, 100, 0),
					new OrderItem("Candy Corn", none, 4), new OrderItem("Gummy", any, 2),
					new OrderItem("Lollipop", any, 2), new OrderItem("Marshmallow", any, 2));
			addItems(newHouse('B', 2, 5, 150, 0),
					new OrderItem("Candy Corn", none, 15));
			addItems(newHouse('C', 6, 3, 250, 0),
					new OrderItem("Gummy", any, 5), new OrderItem("Marshmallow", any, 5),
					new OrderItem("Pastillas", any, 5), new OrderItem("Yema", any, 5),
					new OrderItem("Polvoron", any, 5));
		} else if (atRank == 1) {
			Factory f3 = newFactory(3, 0, 0, 1, grid);
			f3.addAllowedCandy("Pastillas", four);
			f3.addAllowedCandy("Yema", four);
			f3.addAllowedCandy("Polvoron", four);

			addItems(newHouse('D', 6, 8, 400, 1),
					new OrderItem("Candy Corn", none, 5), new OrderItem("Candy Cane", none, 5),
					new OrderItem("Pastillas", any, 10), new OrderItem("Yema", any, 10),
					new OrderItem("Polvoron", any, 10));
		} else if (atRank == 2) {
			Factory f4 = newFactory(4, 10, 10, 2, grid);
			String[] f4Types = {"Gummy", "Lollipop", "Marshmallow", "Pastillas", "Yema", "Polvoron"};
			for (int i = 0; i < f4Types.length; i++) {
				f4.addAllowedCandy(f4Types[i], tablea);
			}

			addItems(newHouse('E', 6, 0, 300, 2),
					new OrderItem("Candy Corn", none, 10), new OrderItem("Yema", any, 5),
					new OrderItem("Pastillas", any, 5), new OrderItem("Lollipop", "Ube", 5),
					new OrderItem("Lollipop", "Macapuno", 5));
			addItems(newHouse('F', 1, 10, 300, 2),
					new OrderItem("Gummy", "Tablea", 7), new OrderItem("Marshmallow", "Tablea", 7),
					new OrderItem("Pastillas", "Tablea", 8), new OrderItem("Polvoron", "Tablea", 8));
			addItems(newHouse('G', 0, 4, 400, 2),
					new OrderItem("Pastillas", any, 20), new OrderItem("Pastillas", "Durian", 10),
					new OrderItem("Pastillas", "Jackfruit", 10));
			addItems(newHouse('H', 10, 6, 300, 2),
					new OrderItem("Polvoron", any, 10), new OrderItem("Yema", any, 5),
					new OrderItem("Pastillas", any, 5), new OrderItem("Gummy", "Mango", 5),
					new OrderItem("Marshmallow", "Pandan", 5));
		} else if (atRank == 3) {
			Factory f5 = newFactory(5, 10, 0, 3, grid);
			f5.addAllowedCandy("Gummy", jackDurian);
			f5.addAllowedCandy("Lollipop", jackDurian);
			f5.addAllowedCandy("Marshmallow", jackDurian);
			Factory f6 = newFactory(6, 6, 12, 3, grid);
			f6.addAllowedCandy("Lollipop", allFlavors);
			Factory f7 = newFactory(7, 12, 5, 3, grid);
			f7.addAllowedCandy("Gummy", allFlavors);
			Factory f8 = newFactory(8, 0, 6, 3, grid);
			f8.addAllowedCandy("Marshmallow", allFlavors);

			addItems(newHouse('I', 3, 0, 450, 3),
					new OrderItem("Lollipop", "Jackfruit", 9), new OrderItem("Lollipop", "Durian", 9),
					new OrderItem("Lollipop", "Pandan", 9), new OrderItem("Lollipop", "Ube", 9),
					new OrderItem("Lollipop", "Macapuno", 9));
			addItems(newHouse('J', 0, 3, 350, 3),
					new OrderItem("Candy Corn", none, 5), new OrderItem("Marshmallow", "Mango", 6),
					new OrderItem("Yema", "Mango", 7), new OrderItem("Pastillas", "Mango", 8),
					new OrderItem("Gummy", "Mango", 9));
			addItems(newHouse('K', 0, 9, 400, 3),
					new OrderItem("Gummy", "Ube", 10), new OrderItem("Gummy", "Mango", 10),
					new OrderItem("Gummy", "Macapuno", 10), new OrderItem("Gummy", "Pandan", 10));
			addItems(newHouse('L', 5, 12, 300, 3),
					new OrderItem("Pastillas", "Ube", 10), new OrderItem("Yema", "Ube", 10),
					new OrderItem("Polvoron", "Ube", 10));
			addItems(newHouse('M', 12, 12, 300, 3),
					new OrderItem("Pastillas", "Pandan", 10), new OrderItem("Yema", "Pandan", 10),
					new OrderItem("Polvoron", "Pandan", 10));
		} else if (atRank == 4) {
			Factory f9 = newFactory(9, 0, 0, 4, grid);
			f9.addAllowedCandy("Candy Corn", none);
			f9.addAllowedCandy("Candy Cane", none);
			f9.addAllowedCandy("Pastillas", ubeMango);
			f9.addAllowedCandy("Yema", ubeMango);
			f9.addAllowedCandy("Polvoron", ubeMango);
			Factory f10 = newFactory(10, 2, 14, 4, grid);
			f10.addAllowedCandy("Pastillas", macPanJackDur);
			f10.addAllowedCandy("Yema", macPanJackDur);
			f10.addAllowedCandy("Polvoron", macPanJackDur);

			addItems(newHouse('N', 14, 3, 250, 4),
					new OrderItem("Candy Cane", none, 16), new OrderItem("Polvoron", "Jackfruit", 3),
					new OrderItem("Polvoron", "Durian", 3), new OrderItem("Lollipop", "Tablea", 3));
			addItems(newHouse('O', 0, 14, 1000, 4),
					new OrderItem("Candy Cane", none, 100));
			addItems(newHouse('P', 10, 14, 250, 4),
					new OrderItem("Candy Corn", none, 5), new OrderItem("Candy Cane", none, 5),
					new OrderItem("Pastillas", "Macapuno", 5), new OrderItem("Yema", "Macapuno", 5),
					new OrderItem("Polvoron", "Macapuno", 5));
		}
		// refresh only newly unlocked factories
		for (int i = 0; i < factories.size(); i++) {
			if (factories.get(i).getIntroRank() == atRank) {
				factories.get(i).refreshGrid();
			}
		}
	}

	/**
	 * Helper to create and register a new factory.
	 *
	 * @param id        factory id
	 * @param col       column coordinate
	 * @param row       row coordinate
	 * @param introRank unlock rank
	 * @param grid      initial grid size
	 * @return created factory
	 */
	private Factory newFactory(int id, int col, int row, int introRank, int grid) {
		Factory f = new Factory(id, col, row, introRank, grid);
		factories.add(f);
		return f;
	}

	/**
	 * Helper to create and register a new house.
	 *
	 * @param letter    house letter
	 * @param col       column coordinate
	 * @param row       row coordinate
	 * @param xp        XP reward
	 * @param introRank unlock rank
	 * @return created house
	 */
	private House newHouse(char letter, int col, int row, int xp, int introRank) {
		House h = new House(letter, col, row, xp, introRank);
		houses.add(h);
		return h;
	}

	/**
	 * Adds multiple order items to a house.
	 *
	 * @param house target house
	 * @param items order requirements to add
	 */
	private void addItems(House house, OrderItem... items) {
		for (int i = 0; i < items.length; i++) {
			house.addOrderRequirement(items[i].getType(), items[i].getFlavor(), items[i].getQuantity());
		}
	}

	/**
	 * Refreshes the candy grids of all unlocked factories.
	 */
	public void refreshAllFactories() {
		for (int i = 0; i < factories.size(); i++) {
			factories.get(i).refreshGrid();
		}
	}

	/**
	 * Returns true if the coordinates fall within the current map bounds.
	 *
	 * @param x column index
	 * @param y row index
	 * @return true if inside map bounds
	 */
	public boolean isValidPosition(int x, int y) {
		return x >= 0 && x < mapSize && y >= 0 && y < mapSize;
	}

	/**
	 * Returns the building located at the given map coordinates, or null if empty.
	 *
	 * @param x column index
	 * @param y row index
	 * @return building at (x, y), or null
	 */
	public Building getBuildingAt(int x, int y) {
		Building found = null;
		ArrayList<Building> all = getBuildings();
		for (int i = 0; i < all.size() && found == null; i++) {
			if (all.get(i).isAt(x, y)) {
				found = all.get(i);
			}
		}
		return found;
	}

	/**
	 * Returns a combined list of all unlocked buildings (home, factories, and houses).
	 *
	 * @return list of all buildings
	 */
	public ArrayList<Building> getBuildings() {
		ArrayList<Building> all = new ArrayList<>();
		all.add(home);
		all.addAll(factories);
		all.addAll(houses);
		return all;
	}

	/**
	 * Finds all unlocked factories that produce the specified candy.
	 *
	 * @param type   candy type
	 * @param flavor candy flavor, Candy.NO_FLAVOR, or Candy.ANY_FLAVOR
	 * @return list of matching factories
	 */
	public ArrayList<Factory> findFactoriesProducing(String type, String flavor) {
		ArrayList<Factory> result = new ArrayList<>();
		for (int i = 0; i < factories.size(); i++) {
			if (factories.get(i).produces(type, flavor)) {
				result.add(factories.get(i));
			}
		}
		return result;
	}

	/**
	 * Counts how many unlocked houses have had their orders delivered.
	 *
	 * @return number of delivered houses
	 */
	public int countDelivered() {
		int done = 0;
		for (int i = 0; i < houses.size(); i++) {
			if (houses.get(i).isDelivered()) {
				done++;
			}
		}
		return done;
	}

	/**
	 * Returns true if every unlocked house has been delivered to.
	 *
	 * @return true if all houses are delivered
	 */
	public boolean allDelivered() {
		return countDelivered() == houses.size();
	}

	/**
	 * Returns the current world rank.
	 *
	 * @return world rank
	 */
	public int getRank() {
		return rank;
	}

	/**
	 * Returns the map side length.
	 *
	 * @return map size
	 */
	public int getMapSize() {
		return mapSize;
	}

	/**
	 * Returns the player's home building.
	 *
	 * @return home building
	 */
	public Home getHome() {
		return home;
	}

	/**
	 * Returns a copy of the unlocked factories list.
	 *
	 * @return list of factories
	 */
	public ArrayList<Factory> getFactories() {
		return new ArrayList<>(factories);
	}

	/**
	 * Returns a copy of the unlocked houses list.
	 *
	 * @return list of houses
	 */
	public ArrayList<House> getHouses() {
		return new ArrayList<>(houses);
	}
}
