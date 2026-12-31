package dev.rimehold.world;

import com.mojang.serialization.Codec;
import dev.rimehold.Rimehold;
import dev.rimehold.entity.Foe;
import dev.rimehold.entity.ModEntities;
import dev.rimehold.entity.Npc;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Places the map's people and enemies when a player first comes near, and refills enemies after five days. */
public final class Director {
	private static final long REFILL_TICKS = 24000L * 5;

	/** role is null for enemies. once means the spawn never refills. */
	public record Spawn(String id, int x, int y, int z, EntityType<? extends Mob> type, Npc.Role role, boolean once) {}

	private static final AttachmentType<Map<String, Long>> PLACED = AttachmentRegistry.<Map<String, Long>>builder()
		.persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG)).buildAndRegister(Rimehold.id("placed"));

	private static final int MX = Realm.MINE.x(), MY = Realm.MINE.y() + 1, MZ = Realm.MINE.z();
	private static final int VX = Realm.VILLAGE.x(), VY = Realm.VILLAGE.y() + 1, VZ = Realm.VILLAGE.z();
	private static final int CX = Realm.CAMP.x(), CY = Realm.CAMP.y() + 1, CZ = Realm.CAMP.z();
	private static final int BX = Realm.BARROW.x(), BY = Realm.BARROW.y() - 19, BZ = Realm.BARROW.z();

	public static final List<Spawn> SPAWNS = List.of(
		npc("warden", MX - 4, MY, MZ - 6, Npc.Role.WARDEN),
		npc("reeve", VX, VY, VZ + 21, Npc.Role.REEVE),
		npc("smith", VX + 29, VY, VZ, Npc.Role.SMITH),
		npc("keeper", VX + 5, VY, VZ - 21, Npc.Role.KEEPER),
		foe("bandit1", CX + 5, CY, CZ - 3, ModEntities.BANDIT),
		foe("bandit2", CX + 11, CY, CZ - 5, ModEntities.BANDIT),
		foe("bandit3", CX - 3, CY, CZ + 4, ModEntities.BANDIT),
		foe("bandit4", CX + 2, CY, CZ - 9, ModEntities.BANDIT),
		new Spawn("vash", CX - 5, CY, CZ, ModEntities.BANDIT_CAPTAIN, null, true),
		foe("draugr1", BX - 2, BY, BZ + 28, ModEntities.DRAUGR),
		foe("draugr2", BX + 2, BY, BZ + 34, ModEntities.DRAUGR),
		foe("draugr3", BX - 2, BY, BZ + 39, ModEntities.DRAUGR),
		foe("draugr4", BX + 2, BY, BZ + 42, ModEntities.DRAUGR),
		foe("draugr5", BX - 4, BY, BZ + 53, ModEntities.DRAUGR),
		new Spawn("quiet_king", BX, BY + 1, BZ + 66, ModEntities.QUIET_KING, null, true)
	);

	private Director() {}

	public static void init() {}

	private static Spawn npc(String id, int x, int y, int z, Npc.Role role) {
		return new Spawn(id, x, y, z, ModEntities.NPC, role, true);
	}

	private static Spawn foe(String id, int x, int y, int z, EntityType<? extends Mob> type) {
		return new Spawn(id, x, y, z, type, null, false);
	}

	public static void tick(ServerLevel level) {
		if (level.getGameTime() % 20 != 0 || level.players().isEmpty()) return;
		Map<String, Long> placed = new HashMap<>(level.getAttachedOrElse(PLACED, Map.of()));
		boolean changed = false;
		for (Spawn s : SPAWNS) {
			Long at = placed.get(s.id);
			if (at != null && (s.once || level.getGameTime() - at < REFILL_TICKS)) continue;
			boolean near = false, close = false;
			for (ServerPlayer p : level.players()) {
				double d = p.distanceToSqr(s.x, s.y, s.z);
				near |= d < 56 * 56;
				close |= d < 24 * 24;
			}
			// A refill must not appear in front of someone; a first visit always places it.
			if (!near || (at != null && close)) continue;
			if (place(level, s) != null) {
				placed.put(s.id, level.getGameTime());
				changed = true;
			}
		}
		if (changed) level.setAttached(PLACED, placed);
	}

	public static Mob place(ServerLevel level, Spawn s) {
		Mob mob = s.type.create(level);
		if (mob == null) return null;
		mob.moveTo(s.x + 0.5, s.y, s.z + 0.5, 180, 0);
		mob.setPersistenceRequired();
		if (mob instanceof Npc npc) npc.setRole(s.role);
		if (mob instanceof Foe foe) foe.arm();
		if (s.type == ModEntities.BANDIT_CAPTAIN) mob.setCustomName(Component.literal("Captain Vash"));
		return level.addFreshEntity(mob) ? mob : null;
	}
}
