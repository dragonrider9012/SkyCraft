package dev.rimehold.rpg;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;

public class PlayerData {
	public static final Codec<PlayerData> CODEC = CompoundTag.CODEC.xmap(PlayerData::fromTag, PlayerData::toTag);

	public int[] levels = new int[Skill.values().length];
	public int[] xp = new int[Skill.values().length];
	public int[] perks = new int[Skill.values().length];
	public int skillUps;
	public int perkPoints;
	public int quest;
	public boolean arrived;
	public boolean stillness;
	public float stamina = 100;

	// Not saved.
	public int powerCooldown;
	public int stillnessCooldown;

	public PlayerData() {
		Arrays.fill(levels, 5);
	}

	public int level() {
		return 1 + skillUps / 5;
	}

	public float maxStamina() {
		return 100 + (level() - 1) * 5;
	}

	public static int xpNeeded(int level) {
		return 20 + level * 5;
	}

	public CompoundTag toTag() {
		CompoundTag t = new CompoundTag();
		t.putIntArray("levels", levels.clone());
		t.putIntArray("xp", xp.clone());
		t.putIntArray("perks", perks.clone());
		t.putInt("skillUps", skillUps);
		t.putInt("perkPoints", perkPoints);
		t.putInt("quest", quest);
		t.putBoolean("arrived", arrived);
		t.putBoolean("stillness", stillness);
		t.putFloat("stamina", stamina);
		return t;
	}

	public static PlayerData fromTag(CompoundTag t) {
		PlayerData d = new PlayerData();
		copy(t.getIntArray("levels"), d.levels);
		copy(t.getIntArray("xp"), d.xp);
		copy(t.getIntArray("perks"), d.perks);
		d.skillUps = t.getInt("skillUps");
		d.perkPoints = t.getInt("perkPoints");
		d.quest = t.getInt("quest");
		d.arrived = t.getBoolean("arrived");
		d.stillness = t.getBoolean("stillness");
		if (t.contains("stamina")) d.stamina = t.getFloat("stamina");
		return d;
	}

	private static void copy(int[] from, int[] to) {
		System.arraycopy(from, 0, to, 0, Math.min(from.length, to.length));
	}
}
