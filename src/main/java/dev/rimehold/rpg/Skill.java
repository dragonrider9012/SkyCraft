package dev.rimehold.rpg;

/** Skills improve through use. Each has three perks, unlocked at levels 15, 30 and 50. */
public enum Skill {
	BLADES("Blades", "Melee damage", "Honed Edge", "Heavy Hand", "Reaper's Rhythm"),
	ARCHERY("Archery", "Bow damage", "Steady Breath", "Long Eye", "Winter Hawk"),
	GUARD("Guard", "Damage resisted", "Set Feet", "Stone Shoulder", "Unmoved"),
	STEALTH("Stealth", "Sneak attack damage", "Soft Snow", "Knife in the Dark", "Unseen"),
	MINING("Mining", "Chance of extra ore", "Vein Sense", "Deep Lungs", "Mountain's Friend"),
	SMITHING("Smithing", "Rimesteel weapon damage", "Hot Iron", "Cold Quench", "Master's Mark");

	public static final int[] PERK_LEVELS = {15, 30, 50};
	public final String title;
	public final String effect;
	public final String[] perks;

	Skill(String title, String effect, String... perks) {
		this.title = title;
		this.effect = effect;
		this.perks = perks;
	}
}
