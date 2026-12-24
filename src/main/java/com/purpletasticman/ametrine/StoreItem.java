package com.purpletasticman.ametrine;

// One thing in the Wardrobe. Rows of the store_items table end up here.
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
		this.id = id;
		this.name = name;
		this.kind = kind;
		this.section = section;
		this.description = description;
		this.price = price;
		this.currency = currency;
		this.rarity = rarity;
	}

	public boolean isEmote() {
		return "emote".equals(kind);
	}

	public boolean isFree() {
		return price <= 0;
	}

	public boolean isUnobtainable() {
		return "unobtainable".equals(rarity);
	}

	// "amethyst" was the old name of the second currency
	public boolean usesAmetrine() {
		return "ametrine".equals(currency) || "amethyst".equals(currency);
	}

	public String sectionName() {
		return section == null || section.isBlank() ? "General" : section;
	}

	public String badgeText() {
		return badge == null ? "" : badge;
	}
}
