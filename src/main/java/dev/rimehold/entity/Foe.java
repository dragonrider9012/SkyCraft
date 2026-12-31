package dev.rimehold.entity;

import dev.rimehold.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Shared melee behaviour for bandits and draugr. */
public class Foe extends Monster {
	public Foe(EntityType<? extends Foe> type, Level level) {
		super(type, level);
		this.xpReward = 8;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
		goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7, 0.0005f));
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6f));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	public boolean isDraugr() {
		return getType() == ModEntities.DRAUGR || getType() == ModEntities.QUIET_KING;
	}

	/** Gives the weapon that suits this enemy. Called when the map places it. */
	public void arm() {
		ItemStack weapon;
		if (getType() == ModEntities.QUIET_KING) weapon = new ItemStack(ModItems.QUIET_KINGS_OATH);
		else if (getType() == ModEntities.BANDIT_CAPTAIN) weapon = new ItemStack(ModItems.WAR_AXE);
		else if (isDraugr()) weapon = new ItemStack(random.nextInt(3) == 0 ? ModItems.BARROW_BLADE : Items.STONE_SWORD);
		else weapon = new ItemStack(random.nextBoolean() ? Items.IRON_SWORD : Items.STONE_AXE);
		setItemSlot(EquipmentSlot.MAINHAND, weapon);
		boolean named = getType() == ModEntities.QUIET_KING || getType() == ModEntities.BANDIT_CAPTAIN;
		setDropChance(EquipmentSlot.MAINHAND, named ? 2f : 0.1f);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isDraugr() ? SoundEvents.STRAY_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return isDraugr() ? SoundEvents.STRAY_HURT : SoundEvents.PLAYER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return isDraugr() ? SoundEvents.STRAY_DEATH : SoundEvents.PLAYER_DEATH;
	}
}
