/**
 * Represents a single item requirement in a house's candy order.
 */
public class OrderItem {
	// Required candy type.
	private String type;

	// Required flavor, NO_FLAVOR, or ANY_FLAVOR.
	private String flavor;

	// Number of candies needed.
	private int quantity;

	/**
	 * Creates an order item with the specified type, flavor, and quantity.
	 *
	 * @param type     required candy type
	 * @param flavor   required flavor, Candy.NO_FLAVOR, or Candy.ANY_FLAVOR
	 * @param quantity number of candies required
	 */
	public OrderItem(String type, String flavor, int quantity) {
		this.type = type;
		this.flavor = flavor;
		this.quantity = quantity;
	}

	/**
	 * Returns the required candy type.
	 *
	 * @return candy type
	 */
	public String getType() {
		return type;
	}

	/**
	 * Returns the required flavor.
	 *
	 * @return flavor, Candy.NO_FLAVOR, or Candy.ANY_FLAVOR
	 */
	public String getFlavor() {
		return flavor;
	}

	/**
	 * Returns the required quantity.
	 *
	 * @return quantity needed
	 */
	public int getQuantity() {
		return quantity;
	}

	/**
	 * Returns true if this requirement accepts any flavor.
	 *
	 * @return true when flavor is Candy.ANY_FLAVOR
	 */
	public boolean isAnyFlavor() {
		return flavor.equalsIgnoreCase(Candy.ANY_FLAVOR);
	}

	/**
	 * Formats the order item for display (e.g. "5x Lollipop (Ube)").
	 *
	 * @return formatted order line
	 */
	@Override
	public String toString() {
		String detail = "";
		if (isAnyFlavor()) {
			detail = " (any flavor)";
		} else if (!flavor.equalsIgnoreCase(Candy.NO_FLAVOR)) {
			detail = " (" + flavor + ")";
		}
		return quantity + "x " + type + detail;
	}
}
