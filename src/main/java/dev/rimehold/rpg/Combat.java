package dev.rimehold.rpg;

import dev.rimehold.ModItems;
import dev.rimehold.net.Net;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class Combat {
	private static final float POWER_COST = 30;

	private Combat() {}

	public static void init() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (entity instanceof ServerPlayer p && source.getEntity() instanceof LivingEntity) {
				Progression.addXp(p, Skill.GUARD, blocked ? 6 : 3);
			}
			if (source.getEntity() instanceof ServerPlayer p && entity instanceof Mob && taken > 0) {
				boolean ranged = source.is(DamageTypeTags.IS_PROJECTILE);
				Progression.addXp(p, ranged ? Skill.ARCHERY : Skill.BLADES, 4 + (int) Math.min(taken, 10));
				if (p.isCrouching()) Progression.addXp(p, Skill.STEALTH, 6);
			}
		});
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer p) || p.isCreative() || !state.is(ConventionalBlockTags.ORES)) return;
			if (!p.hasCorrectToolForDrops(state)) return;
			PlayerData d = Progression.get(p);
			if (p.getRandom().nextFloat() < d.perks[Skill.MINING.ordinal()] * 0.12f) {
				Block.dropResources(state, level, pos, blockEntity, p, p.getMainHandItem());
			}
			Progression.addXp(p, Skill.MINING, 10);
		});
	}

	public static float scaleDamage(LivingEntity target, DamageSource source, float amount) {
		if (target.level().isClientSide) return amount;
		if (source.getEntity() instanceof ServerPlayer p && p != target) {
			PlayerData d = Progression.get(p);
			boolean ranged = source.is(DamageTypeTags.IS_PROJECTILE);
			int skill = (ranged ? Skill.ARCHERY : Skill.BLADES).ordinal();
			amount *= 1 + (d.levels[skill] - 5) * 0.006f + d.perks[skill] * 0.10f;
			if (!ranged && ModItems.isRimesteel(p.getMainHandItem())) {
				amount += d.perks[Skill.SMITHING.ordinal()] + (d.levels[Skill.SMITHING.ordinal()] - 5) * 0.02f;
			}
			if (p.isCrouching() && target instanceof Mob mob && mob.getTarget() == null) {
				amount *= 2 + d.perks[Skill.STEALTH.ordinal()] * 0.5f;
				p.displayClientMessage(Component.literal("Sneak attack!"), true);
			}
		}
		if (target instanceof ServerPlayer p && source.getEntity() instanceof LivingEntity) {
			PlayerData d = Progression.get(p);
			int g = Skill.GUARD.ordinal();
			amount *= 1 - Math.min(0.35f, (d.levels[g] - 5) * 0.002f + d.perks[g] * 0.05f);
		}
		return amount;
	}

	public static void powerAttack(ServerPlayer p) {
		PlayerData d = Progression.get(p);
		if (p.isSpectator() || !p.isAlive() || d.powerCooldown > 0) return;
		if (d.stamina < POWER_COST) {
			p.displayClientMessage(Component.literal("Not enough stamina"), true);
			return;
		}
		d.stamina -= POWER_COST;
		d.powerCooldown = 20;
		p.swing(InteractionHand.MAIN_HAND, true);
		p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1f, 0.6f);
		double reach = p.entityInteractionRange() + 0.5;
		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getViewVector(1f).scale(reach);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, eye, eye.add(look),
			p.getBoundingBox().expandTowards(look).inflate(1),
			e -> e instanceof LivingEntity && e.isPickable() && !e.isSpectator(), reach * reach);
		if (hit != null && hit.getEntity() instanceof LivingEntity target && p.hasLineOfSight(target)) {
			float damage = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.9f;
			if (target.hurt(p.damageSources().playerAttack(p), damage)) {
				target.knockback(1.1, p.getX() - target.getX(), p.getZ() - target.getZ());
				((ServerLevel) p.level()).sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 16, 0.3, 0.3, 0.3, 0.2);
			}
		}
		Net.sync(p);
	}

	/** The first dragon-gift: everything hostile nearby stops, as if winter had taken hold of it. */
	public static void stillness(ServerPlayer p) {
		PlayerData d = Progression.get(p);
		if (!d.stillness || !p.isAlive() || p.isSpectator()) return;
		if (d.stillnessCooldown > 0) {
			p.displayClientMessage(Component.literal("The echo has not returned (" + (d.stillnessCooldown / 20 + 1) + "s)"), true);
			return;
		}
		d.stillnessCooldown = 600;
		ServerLevel level = (ServerLevel) p.level();
		for (Monster m : level.getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(9))) {
			m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
			m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2));
			m.setTicksFrozen(200);
		}
		level.sendParticles(ParticleTypes.SNOWFLAKE, p.getX(), p.getY() + 1, p.getZ(), 300, 4, 1, 4, 0.05);
		level.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 0.5f);
	}

	public static void tick(ServerPlayer p) {
		PlayerData d = Progression.get(p);
		if (d.powerCooldown > 0) d.powerCooldown--;
		if (d.stillnessCooldown > 0) d.stillnessCooldown--;
		float before = d.stamina;
		if (p.isSprinting() && !p.isCreative()) d.stamina = Math.max(0, d.stamina - 0.35f);
		else if (d.powerCooldown == 0) d.stamina = Math.min(d.maxStamina(), d.stamina + 0.7f);
		if (before != d.stamina && p.tickCount % 4 == 0) Net.sync(p);
	}
}
