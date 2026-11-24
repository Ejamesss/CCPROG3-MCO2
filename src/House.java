import java.util.ArrayList;

/**
 * Represents a house on the world map with a single candy order and XP reward.
 * Once delivered, the house no longer triggers delivery prompts.
 */
public class House extends Building {
	// House identifier letter (A to P).
	private char letter;

	// XP awarded when the order is fulfilled.
	private int xpReward;

	// Delivery completion flag.
	private boolean delivered;

	// List of candy items requested by this house.
	private ArrayList<OrderItem> order;

	/**
	 * Constructs a house with an empty order.
	 *
	 * @param letter    house letter
	 * @param x         column on the map
	 * @param y         row on the map
	 * @param xpReward  XP earned upon delivery
	 * @param introRank rank at which the house appears
	 */
	public House(char letter, int x, int y, int xpReward, int introRank) {
		super(x, y, introRank);
		this.letter = letter;
		this.xpReward = xpReward;
		this.delivered = false;
		this.order = new ArrayList<>();
	}

	/**
	 * Appends a required candy item to this house's order.
	 *
	 * @param type     candy type
	 * @param flavor   flavor, Candy.NO_FLAVOR, or Candy.ANY_FLAVOR
	 * @param quantity number of candies required
	 */
	public void addOrderRequirement(String type, String flavor, int quantity) {
		order.add(new OrderItem(type, flavor, quantity));
	}

	/**
	 * Matches candies from the player's inventory against the order.
	 * Specific-flavor items are matched first so wildcard items do not consume them.
	 *
	 * @param inventory player's current candies
	 * @param shortages optional list that receives shortage descriptions
	 * @return candies selected to satisfy the order
	 */
	private ArrayList<Candy> allocate(ArrayList<Candy> inventory, ArrayList<String> shortages) {
		ArrayList<Candy> pool = new ArrayList<>(inventory);
		ArrayList<Candy> chosen = new ArrayList<>();
		// match specific flavors first, then any-flavor items
		for (int pass = 0; pass < 2; pass++) {
			for (int i = 0; i < order.size(); i++) {
				OrderItem item = order.get(i);
				if (item.isAnyFlavor() == (pass == 1)) {
					int found = 0;
					for (int j = 0; j < pool.size() && found < item.getQuantity(); ) {
						Candy c = pool.get(j);
						if (c.matches(item.getType(), item.getFlavor())) {
							chosen.add(c);
							pool.remove(j);
							found++;
						} else {
							j++;
						}
					}
					if (found < item.getQuantity() && shortages != null) {
						shortages.add("Missing " + (item.getQuantity() - found) + " of " + item);
					}
				}
			}
		}
		return chosen;
	}

	/**
	 * Returns descriptions of any order items missing from the given inventory.
	 *
	 * @param inventory player's candies
	 * @return list of missing item messages (empty if order can be fulfilled)
	 */
	public ArrayList<String> findShortages(ArrayList<Candy> inventory) {
		ArrayList<String> shortages = new ArrayList<>();
		allocate(inventory, shortages);
		return shortages;
	}

	/**
	 * Checks if the given inventory has enough candies to fulfill this house's order.
	 *
	 * @param inventory player's candies
	 * @return true if all requirements are met
	 */
	public boolean canFulfill(ArrayList<Candy> inventory) {
		return findShortages(inventory).isEmpty();
	}

	/**
	 * Selects the candies from the inventory to hand over for delivery.
	 *
	 * @param inventory player's candies
	 * @return list of candies to deliver, or null if the order cannot be fulfilled
	 */
	public ArrayList<Candy> selectCandiesForDelivery(ArrayList<Candy> inventory) {
		ArrayList<String> shortages = new ArrayList<>();
		ArrayList<Candy> chosen = allocate(inventory, shortages);
		if (!shortages.isEmpty()) {
			chosen = null;
		}
		return chosen;
	}

	/**
	 * Returns the total number of candies required across all order items.
	 *
	 * @return total candy quantity
	 */
	public int getTotalQuantity() {
		int total = 0;
		for (int i = 0; i < order.size(); i++) {
			total += order.get(i).getQuantity();
		}
		return total;
	}

	/**
	 * Returns the house letter.
	 *
	 * @return house letter
	 */
	public char getLetter() {
		return letter;
	}

	/**
	 * Returns the XP reward for completing this order.
	 *
	 * @return XP reward
	 */
	public int getXpReward() {
		return xpReward;
	}

	/**
	 * Returns whether this house's order has been delivered.
	 *
	 * @return true if delivered
	 */
	public boolean isDelivered() {
		return delivered;
	}

	/**
	 * Sets the delivery status of this house.
	 *
	 * @param delivered true if delivered
	 */
	public void setDelivered(boolean delivered) {
		this.delivered = delivered;
	}

	/**
	 * Returns a copy of this house's order list.
	 *
	 * @return list of order items
	 */
	public ArrayList<OrderItem> getOrder() {
		return new ArrayList<>(order);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return "House " followed by the letter
	 */
	@Override
	public String getName() {
		return "House " + letter;
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return "#" + letter if pending, or "x" + letter if delivered
	 */
	@Override
	public String getMapLabel() {
		return (delivered ? "x" : "#") + letter;
	}

	/**
	 * Returns true only while the house has not yet been delivered to.
	 *
	 * @return true if still undelivered
	 */
	@Override
	public boolean hasEvent() {
		return !delivered;
	}

	/**
	 * Builds a summary of the order and whether the player has enough candies.
	 *
	 * @param player the player who arrived
	 * @return arrival message with order details
	 */
	@Override
	public String getArrivalMessage(Player player) {
		StringBuilder text = new StringBuilder("You arrived at " + getName() + ". Order:");
		for (int i = 0; i < order.size(); i++) {
			text.append("\n  - ").append(order.get(i));
		}
		text.append("\n  Reward: ").append(xpReward).append(" XP");
		ArrayList<String> shortages = findShortages(player.getInventory());
		if (shortages.isEmpty()) {
			text.append("\nYou have every candy this house ordered.");
		} else {
			text.append("\nYou do not have enough candy to make this delivery:");
			for (int i = 0; i < shortages.size(); i++) {
				text.append("\n  - ").append(shortages.get(i));
			}
			text.append("\nYou can stay here or keep traveling.");
		}
		return text.toString();
	}

	/**
	 * Returns a delivery confirmation prompt if the player can fulfill the order.
	 *
	 * @param player the player who arrived
	 * @return prompt string, or null if items are missing
	 */
	@Override
	public String getPrompt(Player player) {
		String prompt = null;
		if (canFulfill(player.getInventory())) {
			prompt = "You have everything. Deliver the order to " + getName() + "?";
		}
		return prompt;
	}

	/**
	 * Executes the delivery to this house.
	 *
	 * @param game active game model
	 * @return delivery result message
	 */
	@Override
	public String accept(GameModel game) {
		return game.deliver(this);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @param player the player
	 * @return cancellation message
	 */
	@Override
	public String decline(Player player) {
		return "Delivery cancelled. You can keep traveling.";
	}
}
