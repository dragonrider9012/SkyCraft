package dev.rimehold.entity;

import dev.rimehold.Rimehold;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

public final class ModEntities {
	public static final EntityType<Foe> DRAUGR = register("draugr", Foe::new, MobCategory.MONSTER);
	public static final EntityType<Foe> BANDIT = register("bandit", Foe::new, MobCategory.MONSTER);
	public static final EntityType<Foe> BANDIT_CAPTAIN = register("bandit_captain", Foe::new, MobCategory.MONSTER);
	public static final EntityType<QuietKing> QUIET_KING = register("quiet_king", QuietKing::new, MobCategory.MONSTER);
	public static final EntityType<Npc> NPC = register("npc", Npc::new, MobCategory.MISC);

	private ModEntities() {}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.EntityFactory<T> factory, MobCategory category) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, Rimehold.id(name),
			EntityType.Builder.of(factory, category).sized(0.6f, 1.95f).eyeHeight(1.7f).clientTrackingRange(10).build(name));
	}

	private static AttributeSupplier.Builder foe(double health, double damage, double speed, double armor) {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, damage)
			.add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.ARMOR, armor).add(Attributes.FOLLOW_RANGE, 20);
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(DRAUGR, foe(26, 3, 0.22, 4));
		FabricDefaultAttributeRegistry.register(BANDIT, foe(20, 2, 0.27, 3));
		FabricDefaultAttributeRegistry.register(BANDIT_CAPTAIN, foe(50, 4, 0.27, 8).add(Attributes.SCALE, 1.1));
		FabricDefaultAttributeRegistry.register(QUIET_KING, foe(140, 6, 0.24, 10).add(Attributes.SCALE, 1.4)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.8));
		FabricDefaultAttributeRegistry.register(NPC, Mob.createMobAttributes());
	}
}
