package me.SuperRonanCraft.AdvancedCustomMenu.references.sDepends;

public class DepEconomy {
	private DepVault vault = new DepVault();
	private DepPoints points = new DepPoints();
	private static DepEconomy instance;

	public DepEconomy() {
		instance = this;
	}

	public static DepEconomy getInstance() {
		return instance;
	}

	public DepVault getVault() {
		return vault;
	}

	public DepPoints getPoints() {
		return points;
	}

	public void register() {
		vault.register();
		points.register();
	}
}
