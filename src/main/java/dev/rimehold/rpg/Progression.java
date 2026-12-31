package dev.rimehold.rpg;

import dev.rimehold.Rimehold;
import dev.rimehold.net.Net;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class Progression {
	public static final AttachmentType<PlayerData> DATA = AttachmentRegistry.<PlayerData>builder()
		.persistent(PlayerData.CODEC).copyOnDeath().initializer(PlayerData::new)
		.buildAndRegister(Rimehold.id("player"));

	private Progression() {}

	public static void init() {}

	public static PlayerData get(Player player) {
		return player.getAttachedOrCreate(DATA);
	}

	public static void addXp(ServerPlayer player, Skill skill, int amount) {
		PlayerData d = get(player);
		int i = skill.ordinal();
		if (amount <= 0 || d.levels[i] >= 100) return;
		d.xp[i] += amount;
		while (d.levels[i] < 100 && d.xp[i] >= PlayerData.xpNeeded(d.levels[i])) {
			d.xp[i] -= PlayerData.xpNeeded(d.levels[i]);
			int before = d.level();
			d.levels[i]++;
			d.skillUps++;
			player.displayClientMessage(Component.literal(skill.title + " increased to " + d.levels[i]).withStyle(ChatFormatting.AQUA), true);
			if (d.level() > before) {
				d.perkPoints++;
				applyHealth(player);
				player.sendSystemMessage(Component.literal("You are now level " + d.level() + ". You have a perk point to spend (K).").withStyle(ChatFormatting.GOLD));
				player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 0.7f);
			}
		}
		Net.sync(player);
	}

	public static void buyPerk(ServerPlayer player, int index) {
		if (index < 0 || index >= Skill.values().length) return;
		PlayerData d = get(player);
		int rank = d.perks[index];
		if (d.perkPoints < 1 || rank >= 3 || d.levels[index] < Skill.PERK_LEVELS[rank]) return;
		d.perkPoints--;
		d.perks[index]++;
		Net.sync(player);
	}

	/** Every character level adds one health point (half a heart), up to 20. */
	public static void applyHealth(ServerPlayer player) {
		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
		if (health == null) return;
		health.addOrReplacePermanentModifier(new AttributeModifier(Rimehold.id("level_health"),
			Math.min(20, get(player).level() - 1), AttributeModifier.Operation.ADD_VALUE));
	}
}
