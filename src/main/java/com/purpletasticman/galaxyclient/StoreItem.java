package com.purpletasticman.galaxyclient;

public class StoreItem {
	public String id;
	public String name;
	public String kind = "cosmetic";
	public String description = "";
	public int price;
	public String currency = "purple_coins";
	public String rarity = "common";
	public String section = "General";
	public String badge = "";

	public StoreItem() {
	}

	public StoreItem(String id, String name, String kind, String section, String description, int price, String currency, String rarity) {
		this.section = section;
		this.id = id;
		this.name = name;
		this.kind = kind;
		this.description = description;
		this.price = price;
		this.currency = currency;
		this.rarity = rarity;
	}

	public boolean isEmote() {
		return "emote".equals(kind);
	}

	public String sectionName() {
		return section == null || section.isBlank() ? "General" : section;
	}

	// colour of the strip along the bottom of the card
	public int barColor() {
		return switch (rarity == null ? "common" : rarity) {
			case "rare" -> 0xFF3A86FF;
			case "epic" -> 0xFFE056FD;
			case "legendary" -> 0xFFFFB703;
			default -> 0xFF9D4EDD;
		};
	}

	public boolean isAmethyst() {
		return "amethyst".equals(currency);
	}

	public String priceText() {
		return price + (isAmethyst() ? " Amethyst" : " Purple Coins");
	}

	public int priceColor() {
		return isAmethyst() ? 0xFFD6A6FF : 0xFFC77DFF;
	}

	// chat colour code used in the button label
	public String rarityCode() {
		return switch (rarity == null ? "common" : rarity) {
			case "rare" -> "\u00a79";
			case "epic" -> "\u00a7d";
			case "legendary" -> "\u00a76";
			default -> "\u00a7f";
		};
	}

	public int rarityColor() {
		return switch (rarity == null ? "common" : rarity) {
			case "rare" -> 0xFF5555FF;
			case "epic" -> 0xFFFF55FF;
			case "legendary" -> 0xFFFFAA00;
			default -> 0xFFFFFFFF;
		};
	}
}
