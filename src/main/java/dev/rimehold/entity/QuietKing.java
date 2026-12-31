package dev.rimehold.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Boss of the first barrow. Breathes frost in a cone and calls his guard once, at half health. */
public class QuietKing extends Foe {
	private final ServerBossEvent bar = new ServerBossEvent(Component.literal("The Quiet King"),
		BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_6);
	private int breathCooldown = 100;
	private boolean calledGuard;

	public QuietKing(EntityType<? extends QuietKing> type, Level level) {
		super(type, level);
		this.xpReward = 80;
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bar.setProgress(getHealth() / getMaxHealth());
		LivingEntity target = getTarget();
		if (target == null) return;
		if (breathCooldown > 0) breathCooldown--;
		if (breathCooldown == 0 && distanceToSqr(target) < 64 && hasLineOfSight(target)) breathe();
		if (!calledGuard && getHealth() < getMaxHealth() / 2) {
			calledGuard = true;
			for (int i = -1; i <= 1; i += 2) {
				Foe guard = ModEntities.DRAUGR.create(level());
				if (guard == null) continue;
				guard.moveTo(getX() + i * 2, getY(), getZ(), getYRot(), 0);
				guard.arm();
				guard.setTarget(target);
				level().addFreshEntity(guard);
			}
		}
	}

	private void breathe() {
		breathCooldown = 140;
		ServerLevel level = (ServerLevel) level();
		Vec3 look = getTarget().position().subtract(position()).normalize();
		playSound(SoundEvents.POWDER_SNOW_BREAK, 2f, 0.5f);
		for (int i = 1; i <= 8; i++) {
			Vec3 at = getEyePosition().add(look.scale(i));
			level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y - 0.3, at.z, 14, i * 0.12, i * 0.12, i * 0.12, 0.02);
		}
		for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(8))) {
			Vec3 to = p.position().subtract(position()).normalize();
			if (to.dot(look) < 0.75 || !hasLineOfSight(p)) continue;
			if (p.hurt(damageSources().mobAttack(this), 6)) {
				p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
				p.setTicksFrozen(p.getTicksRequiredToFreeze() + 60);
			}
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bar.removePlayer(player);
	}
}
