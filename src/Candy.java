/**
 * Represents a candy item with a type and flavor.
 * Candy Corn and Candy Cane do not have flavors.
 */
public class Candy {
	// Flavor value for candies without a flavor.
	public static final String NO_FLAVOR = "None";

	// Flavor value used when an order accepts any flavor.
	public static final String ANY_FLAVOR = "Any";

	// Available candy types.
	private static final String[] TYPES = {"Candy Corn", "Candy Cane", "Gummy", "Lollipop",
			"Marshmallow", "Pastillas", "Yema", "Polvoron"};

	// Available candy flavors.
	private static final String[] FLAVORS = {"Ube", "Mango", "Macapuno", "Pandan",
			"Tablea", "Jackfruit", "Durian"};

	// Candy type.
	private String type;

	// Candy flavor, or NO_FLAVOR.
	private String flavor;

	/**
	 * Constructs a candy with the given type and flavor.
	 *
	 * @param type   the candy type
	 * @param flavor the candy flavor, or NO_FLAVOR
	 */
	public Candy(String type, String flavor) {
		this.type = type;
		this.flavor = flavor;
	}

	/**
	 * Returns the candy type.
	 *
	 * @return candy type
	 */
	public String getType() {
		return type;
	}

	/**
	 * Returns the candy flavor.
	 *
	 * @return candy flavor, or NO_FLAVOR
	 */
	public String getFlavor() {
		return flavor;
	}

	/**
	 * Returns true if this candy satisfies the given type and flavor requirement.
	 *
	 * @param reqType   required candy type
	 * @param reqFlavor required flavor, or ANY_FLAVOR
	 * @return true if this candy matches the requirement
	 */
	public boolean matches(String reqType, String reqFlavor) {
		boolean result = false;
		if (type.equalsIgnoreCase(reqType)) {
			result = reqFlavor.equalsIgnoreCase(ANY_FLAVOR) || flavor.equalsIgnoreCase(reqFlavor);
		}
		return result;
	}

	/**
	 * Checks if another candy has the same type and flavor as this one.
	 *
	 * @param other candy to compare with
	 * @return true if both candies have matching type and flavor
	 */
	public boolean isSameKind(Candy other) {
		return other != null && type.equalsIgnoreCase(other.type)
				&& flavor.equalsIgnoreCase(other.flavor);
	}

	/**
	 * Returns the short label displayed on a factory tile (e.g. "LO-U" or "CORN").
	 *
	 * @return short code for the candy
	 */
	public String getShortCode() {
		String code;
		if (type.equals("Candy Corn")) {
			code = "CORN";
		} else if (type.equals("Candy Cane")) {
			code = "CANE";
		} else {
			code = type.substring(0, 2).toUpperCase() + "-" + flavorCode(flavor);
		}
		return code;
	}

	/**
	 * Returns the abbreviated flavor code used in factory tiles.
	 *
	 * @param flavor flavor name
	 * @return short flavor code, or empty string if flavorless
	 */
	private static String flavorCode(String flavor) {
		String code = "";
		if (flavor.equals("Macapuno")) {
			code = "Mc";
		} else if (!flavor.equals(NO_FLAVOR) && !flavor.isEmpty()) {
			code = flavor.substring(0, 1);
		}
		return code;
	}

	/**
	 * Returns a copy of all candy types in the game.
	 *
	 * @return array of candy types
	 */
	public static String[] getAllTypes() {
		return TYPES.clone();
	}

	/**
	 * Returns a copy of all candy flavors in the game.
	 *
	 * @return array of flavors
	 */
	public static String[] getAllFlavors() {
		return FLAVORS.clone();
	}

	/**
	 * Returns whether the given candy type comes in flavors.
	 *
	 * @param type candy type to check
	 * @return false for Candy Corn and Candy Cane, true otherwise
	 */
	public static boolean typeHasFlavors(String type) {
		return !(type.equalsIgnoreCase("Candy Corn") || type.equalsIgnoreCase("Candy Cane"));
	}

	/**
	 * Returns the full display name of the candy.
	 *
	 * @return formatted candy name
	 */
	@Override
	public String toString() {
		String text = type;
		if (!(flavor.equalsIgnoreCase(NO_FLAVOR) || flavor.isEmpty())) {
			text = flavor + " " + type;
		}
		return text;
	}
}
