package dev.rimehold.entity;

import dev.rimehold.quest.Quests;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Npc extends PathfinderMob {
	public enum Role {
		WARDEN("Warden Ysolt"), REEVE("Reeve Odrun"), SMITH("Tam Coldhand"), KEEPER("Marrit of the Low Lantern");

		public final String title;

		Role(String title) {
			this.title = title;
		}
	}

	private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(Npc.class, EntityDataSerializers.INT);

	public Npc(EntityType<? extends Npc> type, Level level) {
		super(type, level);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ROLE, 0);
	}

	public Role role() {
		return Role.values()[Math.floorMod(entityData.get(ROLE), Role.values().length)];
	}

	public void setRole(Role role) {
		entityData.set(ROLE, role.ordinal());
		setCustomName(Component.literal(role.title));
		setCustomNameVisible(true);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8f));
		goalSelector.addGoal(2, new RandomLookAroundGoal(this));
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) Quests.talk(sp, this);
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		return source.isCreativePlayer() && super.hurt(source, amount);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Role", entityData.get(ROLE));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		entityData.set(ROLE, tag.getInt("Role"));
	}
}
