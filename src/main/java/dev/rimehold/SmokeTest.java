package dev.rimehold;

import dev.rimehold.world.Blueprint;
import dev.rimehold.world.Director;
import dev.rimehold.world.Realm;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

/** Run by the build server only: generates the map, places every character, and reports anything wrong. */
final class SmokeTest {
	private SmokeTest() {}

	static void run(MinecraftServer server) {
		List<String> problems = new ArrayList<>();
		try {
			ServerLevel realm = server.getLevel(Realm.LEVEL);
			if (realm == null) throw new IllegalStateException("realm dimension missing");
			for (Realm.Site site : Realm.SITES) {
				for (int cx = (site.x() - 34) >> 4; cx <= (site.x() + 34) >> 4; cx++) {
					for (int cz = (site.z() - 34) >> 4; cz <= (site.z() + 78) >> 4; cz++) {
						realm.getChunk(cx, cz);
						Blueprint.in(new ChunkPos(cx, cz)).forEach((pos, state) -> {
							if (!realm.getBlockState(pos).is(state.getBlock())) problems.add("wrong block at " + pos + ": " + realm.getBlockState(pos));
							String table = Blueprint.lootAt(pos);
							if (table == null) return;
							if (!(realm.getBlockEntity(pos) instanceof ChestBlockEntity)) problems.add("no chest at " + pos);
							var key = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(table));
							if (server.reloadableRegistries().getLootTable(key) == LootTable.EMPTY) problems.add("no loot table " + table);
						});
					}
				}
			}
			for (Director.Spawn spawn : Director.SPAWNS) {
				BlockPos feet = new BlockPos(spawn.x(), spawn.y(), spawn.z());
				realm.getChunk(feet);
				if (realm.getBlockState(feet.below()).isAir()) problems.add(spawn.id() + " has no floor");
				Mob mob = Director.place(realm, spawn);
				if (mob == null) problems.add(spawn.id() + " did not spawn");
				else if (!realm.noCollision(mob)) problems.add(spawn.id() + " is stuck in a block at " + feet);
			}
			if (!realm.getBlockState(Realm.START).getCollisionShape(realm, Realm.START).isEmpty()) problems.add("start is blocked");
			for (String recipe : new String[] {"rimesteel_sword", "rimesteel_greatsword", "rimesteel_war_axe", "rimesteel_ingot"}) {
				if (server.getRecipeManager().byKey(Rimehold.id(recipe)).isEmpty()) problems.add("no recipe " + recipe);
			}
		} catch (Throwable t) {
			Rimehold.LOG.error("Smoke test crashed", t);
			problems.add(t.toString());
		}
		problems.stream().limit(40).forEach(p -> Rimehold.LOG.error("SMOKE: {}", p));
		Rimehold.LOG.info(problems.isEmpty() ? "RIMEHOLD SMOKE OK" : "RIMEHOLD SMOKE FAILED: " + problems.size());
		server.halt(false);
	}
}
